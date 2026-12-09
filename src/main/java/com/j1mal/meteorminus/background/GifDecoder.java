/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.background;

import com.mojang.blaze3d.platform.NativeImage;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Decodes a GIF into fully composed frames, applying each frame's disposal method so that nothing smears. */
final class GifDecoder {
    record Frame(NativeImage image, int delayMs) {}

    private static final String IMAGE_FORMAT = "javax_imageio_gif_image_1.0";
    private static final String STREAM_FORMAT = "javax_imageio_gif_stream_1.0";
    private static final String DISPOSE_BACKGROUND = "restoreToBackgroundColor";
    private static final String DISPOSE_PREVIOUS = "restoreToPrevious";
    // Browsers treat missing and tiny delays as 100 ms
    private static final int DEFAULT_DELAY_MS = 100;

    private GifDecoder() {
    }

    /** Streams frames to {@code sink} until the GIF ends, {@code maxFrames} is reached or {@code cancelled} turns true. Runs on whichever thread calls it. */
    static void decode(Path file, int maxFrames, BooleanSupplier cancelled, Consumer<Frame> sink) throws IOException {
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
        if (!readers.hasNext()) throw new IOException("No GIF reader available");

        ImageReader reader = readers.next();

        try (InputStream in = Files.newInputStream(file); ImageInputStream stream = new MemoryCacheImageInputStream(in)) {
            reader.setInput(stream, false);

            int frames = Math.min(reader.getNumImages(true), maxFrames);
            if (frames <= 0) throw new IOException("GIF has no frames");

            int[] size = logicalSize(reader);
            BufferedImage first = reader.read(0);
            int width = size[0] > 0 ? size[0] : first.getWidth();
            int height = size[1] > 0 ? size[1] : first.getHeight();

            BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            BufferedImage saved = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D canvasGraphics = canvas.createGraphics();
            Graphics2D savedGraphics = saved.createGraphics();
            int[] pixels = new int[width * height];

            String previousDisposal = "none";
            int prevX = 0, prevY = 0, prevW = 0, prevH = 0;

            try {
                for (int i = 0; i < frames && !cancelled.getAsBoolean(); i++) {
                    BufferedImage frame = i == 0 ? first : reader.read(i);
                    FrameInfo info = frameInfo(reader.getImageMetadata(i));

                    if (DISPOSE_BACKGROUND.equals(previousDisposal)) {
                        canvasGraphics.setComposite(AlphaComposite.Clear);
                        canvasGraphics.fillRect(prevX, prevY, prevW, prevH);
                    } else if (DISPOSE_PREVIOUS.equals(previousDisposal)) {
                        canvasGraphics.setComposite(AlphaComposite.Src);
                        canvasGraphics.drawImage(saved, 0, 0, null);
                    }

                    if (DISPOSE_PREVIOUS.equals(info.disposal)) {
                        savedGraphics.setComposite(AlphaComposite.Src);
                        savedGraphics.drawImage(canvas, 0, 0, null);
                    }

                    canvasGraphics.setComposite(AlphaComposite.SrcOver);
                    canvasGraphics.drawImage(frame, info.x, info.y, null);

                    canvas.getRGB(0, 0, width, height, pixels, 0, width);
                    sink.accept(new Frame(toNative(pixels, width, height), info.delayMs));

                    previousDisposal = info.disposal;
                    prevX = info.x;
                    prevY = info.y;
                    prevW = frame.getWidth();
                    prevH = frame.getHeight();
                }
            } finally {
                canvasGraphics.dispose();
                savedGraphics.dispose();
            }
        } finally {
            reader.dispose();
        }
    }

    private record FrameInfo(int x, int y, String disposal, int delayMs) {}

    private static FrameInfo frameInfo(IIOMetadata metadata) {
        int x = 0, y = 0, delay = DEFAULT_DELAY_MS;
        String disposal = "none";

        Node root = metadata.getAsTree(IMAGE_FORMAT);

        for (Node node = root.getFirstChild(); node != null; node = node.getNextSibling()) {
            NamedNodeMap attributes = node.getAttributes();
            if (attributes == null) continue;

            switch (node.getNodeName()) {
                case "ImageDescriptor" -> {
                    x = intAttribute(attributes, "imageLeftPosition", 0);
                    y = intAttribute(attributes, "imageTopPosition", 0);
                }
                case "GraphicControlExtension" -> {
                    Node dispose = attributes.getNamedItem("disposalMethod");
                    if (dispose != null) disposal = dispose.getNodeValue();

                    int centiseconds = intAttribute(attributes, "delayTime", 0);
                    delay = centiseconds <= 1 ? DEFAULT_DELAY_MS : centiseconds * 10;
                }
                default -> {
                }
            }
        }

        return new FrameInfo(x, y, disposal, delay);
    }

    private static int[] logicalSize(ImageReader reader) throws IOException {
        IIOMetadata metadata = reader.getStreamMetadata();
        if (metadata == null) return new int[2];

        Node root = metadata.getAsTree(STREAM_FORMAT);

        for (Node node = root.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node.getNodeName().equals("LogicalScreenDescriptor") && node.getAttributes() != null) {
                return new int[]{
                    intAttribute(node.getAttributes(), "logicalScreenWidth", 0),
                    intAttribute(node.getAttributes(), "logicalScreenHeight", 0)
                };
            }
        }

        return new int[2];
    }

    private static int intAttribute(NamedNodeMap attributes, String name, int fallback) {
        Node node = attributes.getNamedItem(name);
        if (node == null) return fallback;

        try {
            return Integer.parseInt(node.getNodeValue());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static NativeImage toNative(int[] argb, int width, int height) {
        NativeImage image = new NativeImage(width, height, false);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixel(x, y, argb[y * width + x]);
            }
        }

        return image;
    }
}
