/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.utils;

import meteordevelopment.meteorclient.gui.WidgetScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

import java.util.List;

/**
 * Stops servers from probing for Meteor or Baritone through translation and keybind components.
 *
 * <p>A server can send a sign, an item name or a chat message that contains a {@code translate} or
 * {@code keybind} component pointing at one of their lang keys. If the client resolves it, and the
 * text is sent back (a sign edit, an anvil rename), the server learns the mod is installed.
 *
 * <p>Protected keys are hidden by default: they resolve as they would on a client without the mod.
 * They only resolve while a trusted screen is open: Meteor's own GUI, or vanilla's key binds screen
 * so the Controls menu keeps its labels. Resolution is lazy, so the check looks at the open screen
 * at the time the text is read instead of at the time the component was built. Every other key is
 * left alone.
 */
public final class MeteorKeyGuard {
    private static final List<String> PROTECTED_NAMESPACES = List.of("meteor-client", "baritone");

    private MeteorKeyGuard() {
    }

    /** Whether the given translation or keybind key must resolve as if the mod was not installed. */
    public static boolean shouldHide(String key) {
        return isProtected(key) && !isTrustedScope();
    }

    private static boolean isProtected(String key) {
        if (key == null) return false;

        for (String namespace : PROTECTED_NAMESPACES) {
            if (key.contains(namespace)) return true;
        }

        return false;
    }

    private static boolean isTrustedScope() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null) return false;

        Screen screen = mc.gui.screen();
        return screen instanceof WidgetScreen || screen instanceof KeyBindsScreen;
    }
}
