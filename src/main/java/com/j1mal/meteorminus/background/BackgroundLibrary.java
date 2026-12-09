/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.background;

import meteordevelopment.meteorclient.MeteorClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Finds the backgrounds bundled with the client and the ones the user added to the Meteor folder. */
public final class BackgroundLibrary {
    public static final int PANORAMA_FACES = 6;

    private static final String BUNDLED_ROOT = "assets/" + MeteorClient.MOD_ID + "/backgrounds";
    private static final String GIFS = "gifs";
    private static final String PANORAMAS = "panoramas";

    private BackgroundLibrary() {
    }

    public static Path userRoot() {
        return MeteorClient.FOLDER.toPath().resolve("backgrounds");
    }

    public static Path faceOf(Path panorama, int face) {
        return panorama.resolve("panorama_" + face + ".png");
    }

    /** Lists every valid background. Paths inside the client jar are resolved through the mod container, so this works in dev runs and packaged builds. */
    public static List<Background> discover() {
        createUserFolders();

        List<Background> backgrounds = new ArrayList<>();

        FabricLoader.getInstance().getModContainer(MeteorClient.MOD_ID)
            .flatMap(container -> container.findPath(BUNDLED_ROOT))
            .ifPresent(root -> scan(root, "bundled", backgrounds));

        scan(userRoot(), "user", backgrounds);

        return backgrounds;
    }

    private static void createUserFolders() {
        try {
            Files.createDirectories(userRoot().resolve(GIFS));
            Files.createDirectories(userRoot().resolve(PANORAMAS));
        } catch (IOException e) {
            MeteorClient.LOG.warn("Could not create the user backgrounds folder", e);
        }
    }

    private static void scan(Path root, String origin, List<Background> out) {
        Path gifs = root.resolve(GIFS);

        if (Files.isDirectory(gifs)) {
            try (Stream<Path> files = Files.list(gifs)) {
                files.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".gif"))
                    .sorted()
                    .forEach(file -> {
                        String name = file.getFileName().toString();
                        out.add(new Background(Background.Kind.Gif, origin + "/gifs/" + name, name, file));
                    });
            } catch (IOException e) {
                MeteorClient.LOG.warn("Could not list GIF backgrounds in {}", gifs, e);
            }
        }

        Path panoramas = root.resolve(PANORAMAS);

        if (Files.isDirectory(panoramas)) {
            try (Stream<Path> folders = Files.list(panoramas)) {
                folders.filter(BackgroundLibrary::isPanorama)
                    .sorted()
                    .forEach(folder -> {
                        // Jar directories may carry a trailing separator
                        String name = folder.getFileName().toString().replace("/", "");
                        out.add(new Background(Background.Kind.Panorama, origin + "/panoramas/" + name, name, folder));
                    });
            } catch (IOException e) {
                MeteorClient.LOG.warn("Could not list panorama backgrounds in {}", panoramas, e);
            }
        }
    }

    private static boolean isPanorama(Path folder) {
        if (!Files.isDirectory(folder)) return false;

        for (int face = 0; face < PANORAMA_FACES; face++) {
            if (!Files.isRegularFile(faceOf(folder, face))) return false;
        }

        return true;
    }
}
