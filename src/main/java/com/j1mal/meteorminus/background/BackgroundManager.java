/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.background;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.gui.screens.extra.AestheticTitleScreen;
import meteordevelopment.meteorclient.systems.extra.MinusAestheticsConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Chooses the title screen background and owns the resources behind it.
 * <p>
 * Panoramas replace the texture vanilla renders its own panorama from, so they spin exactly like the vanilla one.
 */
public final class BackgroundManager {
    public enum Mode {
        RandomAll("Random (All)"),
        RandomGif("Random GIF"),
        RandomPanorama("Random Panorama"),
        Vanilla("Vanilla/Default");

        private final String title;

        Mode(String title) {
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private static final Identifier VANILLA_PANORAMA = Identifier.withDefaultNamespace("textures/gui/title/background/panorama");

    private static @Nullable Background selected;
    private static @Nullable String lastId;
    private static @Nullable GifPlayer gif;
    private static @Nullable AbstractTexture customPanorama;
    private static @Nullable String customPanoramaId;

    private BackgroundManager() {
    }

    /** Picks another background for the current mode, avoiding the previous one when there is a choice. */
    public static void shuffle() {
        MinusAestheticsConfig config = MinusAestheticsConfig.get();
        Mode mode = config != null ? config.backgroundMode.get() : Mode.Vanilla;

        List<Background> pool = mode == Mode.Vanilla ? List.of() : discover(mode);

        if (pool.size() > 1) pool = pool.stream().filter(background -> !background.id().equals(lastId)).toList();

        selected = pool.isEmpty() ? null : pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        lastId = selected != null ? selected.id() : null;
    }

    /** Applies a new selection right away if the title screen is showing, otherwise when it next opens. */
    public static void reshuffle() {
        shuffle();

        if (mc != null && mc.gui != null && mc.gui.screen() instanceof AestheticTitleScreen) ensureLoaded();
    }

    private static List<Background> discover(Mode mode) {
        return BackgroundLibrary.discover().stream()
            .filter(background -> switch (mode) {
                case RandomAll -> true;
                case RandomGif -> background.kind() == Background.Kind.Gif;
                case RandomPanorama -> background.kind() == Background.Kind.Panorama;
                case Vanilla -> false;
            })
            .toList();
    }

    /** Loads whatever is needed for the current selection. Safe to call repeatedly. */
    public static void ensureLoaded() {
        Background background = selected;

        if (background != null && background.kind() == Background.Kind.Panorama) loadPanorama(background);
        else restoreVanillaPanorama();

        if (background != null && background.kind() == Background.Kind.Gif) {
            if (gif == null) gif = new GifPlayer(background.path());
        } else {
            releaseGif();
        }
    }

    /**
     * Draws the selected GIF. Returns false when the caller should draw the panorama instead,
     * which is the case for panoramas, the vanilla mode, and a GIF that is not ready or cannot be decoded.
     */
    /** Whether a GIF is playing, in which case the panorama underneath does not need to be drawn. */
    public static boolean usesGif() {
        return gif != null;
    }

    public static boolean renderGif(GuiGraphicsExtractor graphics, int width, int height) {
        GifPlayer player = gif;
        if (player == null) return false;

        if (player.failed()) {
            releaseGif();
            selected = null;
            return false;
        }

        MinusAestheticsConfig config = MinusAestheticsConfig.get();
        double speed = config != null ? config.gifSpeed.get() : 1;

        return player.render(graphics, width, height, speed);
    }

    /** Frees the GIF textures. The selection is kept so that coming back to the title screen shows the same background. */
    public static void releaseGif() {
        if (gif == null) return;

        gif.close();
        gif = null;
    }

    private static void loadPanorama(Background background) {
        AbstractTexture current = mc.getTextureManager().getTexture(VANILLA_PANORAMA);
        if (customPanorama != null && current == customPanorama && background.id().equals(customPanoramaId)) return;

        try {
            PanoramaPackTexture texture = new PanoramaPackTexture(VANILLA_PANORAMA, background.path());
            mc.getTextureManager().registerAndLoad(VANILLA_PANORAMA, texture);
            customPanorama = texture;
            customPanoramaId = background.id();
        } catch (Exception e) {
            MeteorClient.LOG.warn("Could not load panorama background {}", background.id(), e);
            selected = null;
            customPanorama = null;
            customPanoramaId = null;
            mc.getTextureManager().registerAndLoad(VANILLA_PANORAMA, new CubeMapTexture(VANILLA_PANORAMA));
        }
    }

    private static void restoreVanillaPanorama() {
        if (customPanorama == null) return;

        // A resource reload may already have put the vanilla texture back
        if (mc.getTextureManager().getTexture(VANILLA_PANORAMA) == customPanorama) {
            mc.getTextureManager().registerAndLoad(VANILLA_PANORAMA, new CubeMapTexture(VANILLA_PANORAMA));
        }

        customPanorama = null;
        customPanoramaId = null;
    }
}
