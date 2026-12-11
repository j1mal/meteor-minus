/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.utils;

import java.util.function.Supplier;

/**
 * Stops servers from probing for Meteor through translation and keybind components.
 *
 * <p>A server can send a sign, or an item name for an anvil, that contains a {@code translate} or
 * {@code keybind} component pointing at one of Meteor's lang keys. If the client resolves it, the
 * text it sends back reveals that Meteor is installed. While a guarded section is active, the
 * resolution of Meteor's own keys is replaced with what a client without Meteor would produce.
 * Every other key is left alone.
 */
public final class MeteorKeyGuard {
    private static final String NAMESPACE = "meteor-client";
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private MeteorKeyGuard() {
    }

    /** Whether text that could be sent to a server is currently being resolved. */
    public static boolean isActive() {
        return DEPTH.get() > 0;
    }

    /** Whether the given translation or keybind key belongs to Meteor. */
    public static boolean isMeteorKey(String key) {
        return key != null && key.contains(NAMESPACE);
    }

    /** Runs the supplier with Meteor keys hidden from component resolution. */
    public static <T> T guarded(Supplier<T> action) {
        DEPTH.set(DEPTH.get() + 1);
        try {
            return action.get();
        } finally {
            int depth = DEPTH.get() - 1;
            if (depth <= 0) DEPTH.remove();
            else DEPTH.set(depth);
        }
    }
}
