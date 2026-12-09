/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.background;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Plays a GIF as a full screen background. Frames are decoded off the render thread and uploaded as they arrive,
 * so rendering only advances an index and draws an already uploaded texture.
 */
public final class GifPlayer implements AutoCloseable {
    private static final AtomicInteger NEXT_ID = new AtomicInteger();
    // Keeps very long GIFs from filling memory
    private static final int MAX_FRAMES = 240;
    private static final int MAX_PENDING = 8;
    private static final int UPLOADS_PER_FRAME = 2;

    private final ConcurrentLinkedQueue<GifDecoder.Frame> pending = new ConcurrentLinkedQueue<>();
    private final List<Identifier> frames = new ArrayList<>();
    private final List<Integer> delays = new ArrayList<>();
    private final String prefix = "dynamic_backgrounds/gif_" + NEXT_ID.incrementAndGet() + "/frame_";

    private volatile boolean cancelled;
    private volatile boolean finished;

    private int width, height;
    private int index;
    private long frameStart;

    public GifPlayer(Path file) {
        Thread thread = new Thread(() -> decode(file), "Meteor- GIF decoder");
        thread.setDaemon(true);
        thread.start();
    }

    private void decode(Path file) {
        try {
            GifDecoder.decode(file, MAX_FRAMES, () -> cancelled, frame -> {
                while (pending.size() >= MAX_PENDING && !cancelled) {
                    try {
                        Thread.sleep(5);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        frame.image().close();
                        return;
                    }
                }

                if (cancelled) frame.image().close();
                else pending.add(frame);
            });
        } catch (Exception e) {
            MeteorClient.LOG.warn("Could not decode GIF background {}", file, e);
        } finally {
            finished = true;
            if (cancelled) discardPending();
        }
    }

    /** Whether the GIF failed to produce a single frame, so that the caller can fall back to another background. */
    public boolean failed() {
        return finished && frames.isEmpty() && pending.isEmpty();
    }

    /** Draws the current frame covering the whole screen without stretching. Returns false while nothing is ready to draw. */
    public boolean render(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, double speed) {
        upload();
        if (frames.isEmpty()) return false;

        advance(speed);

        float screenAspect = (float) screenWidth / screenHeight;
        float imageAspect = (float) width / height;
        float u0 = 0, u1 = 1, v0 = 0, v1 = 1;

        if (screenAspect > imageAspect) {
            float visible = imageAspect / screenAspect;
            v0 = (1 - visible) / 2;
            v1 = v0 + visible;
        } else {
            float visible = screenAspect / imageAspect;
            u0 = (1 - visible) / 2;
            u1 = u0 + visible;
        }

        graphics.blit(frames.get(index), 0, 0, screenWidth, screenHeight, u0, u1, v0, v1);
        return true;
    }

    private void upload() {
        for (int i = 0; i < UPLOADS_PER_FRAME; i++) {
            GifDecoder.Frame frame = pending.poll();
            if (frame == null) return;

            width = frame.image().getWidth();
            height = frame.image().getHeight();

            Identifier id = MeteorClient.identifier(prefix + frames.size());
            mc.getTextureManager().register(id, new SmoothTexture(frame.image()));

            frames.add(id);
            delays.add(frame.delayMs());
        }
    }

    /** Backgrounds are scaled up well past their size, so they are filtered instead of showing blocks. */
    private static final class SmoothTexture extends DynamicTexture {
        SmoothTexture(NativeImage image) {
            super(() -> "Meteor- GIF background", image);

            sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }
    }

    private void advance(double speed) {
        long now = System.nanoTime();

        if (frameStart == 0) {
            frameStart = now;
            return;
        }

        long duration = (long) (delays.get(index) * 1_000_000L / speed);
        if (now - frameStart < duration) return;

        int next = index + 1;

        if (next >= frames.size()) {
            // Hold the last frame until the rest has been decoded
            if (!finished) return;
            next = 0;
        }

        index = next;
        frameStart = now;
    }

    private void discardPending() {
        GifDecoder.Frame frame;
        while ((frame = pending.poll()) != null) frame.image().close();
    }

    /** Releases every frame texture. Must be called on the render thread. */
    @Override
    public void close() {
        cancelled = true;

        for (Identifier id : frames) mc.getTextureManager().release(id);
        frames.clear();
        delays.clear();

        discardPending();
    }
}
