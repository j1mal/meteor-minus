/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.background;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.client.renderer.texture.MipmapStrategy;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** The vanilla cube map texture, fed from a folder of {@code panorama_0.png} to {@code panorama_5.png} instead of the resource manager. */
public class PanoramaPackTexture extends CubeMapTexture {
    // Vanilla stacks the faces in this order, as file indices
    private static final int[] FACE_FILES = {1, 3, 5, 4, 0, 2};

    private final Path folder;

    public PanoramaPackTexture(Identifier id, Path folder) {
        super(id);

        this.folder = folder;
    }

    @Override
    public TextureContents loadContents(ResourceManager resourceManager) throws IOException {
        NativeImage stacked = null;

        try {
            int size = 0;

            for (int slot = 0; slot < FACE_FILES.length; slot++) {
                try (NativeImage face = read(BackgroundLibrary.faceOf(folder, FACE_FILES[slot]))) {
                    if (stacked == null) {
                        size = face.getWidth();
                        if (face.getHeight() != size) throw new IOException("Panorama faces must be square: " + folder);

                        stacked = new NativeImage(size, size * FACE_FILES.length, false);
                    } else if (face.getWidth() != size || face.getHeight() != size) {
                        throw new IOException("Panorama faces differ in size: " + folder);
                    }

                    face.copyRect(stacked, 0, 0, 0, slot * size, size, size, false, true);
                }
            }

            return new TextureContents(stacked, new TextureMetadataSection(true, false, MipmapStrategy.MEAN, 0));
        } catch (IOException | RuntimeException e) {
            if (stacked != null) stacked.close();
            throw e;
        }
    }

    private static NativeImage read(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return NativeImage.read(in);
        }
    }
}
