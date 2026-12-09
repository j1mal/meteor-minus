/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.background;

import java.nio.file.Path;

/**
 * A title screen background, either a GIF file or a folder holding the six faces of a panorama.
 *
 * @param id   unique across bundled and user backgrounds, used to avoid repeating the same one twice
 * @param path the GIF file, or the panorama folder
 */
public record Background(Kind kind, String id, String name, Path path) {
    public enum Kind {
        Gif,
        Panorama
    }
}
