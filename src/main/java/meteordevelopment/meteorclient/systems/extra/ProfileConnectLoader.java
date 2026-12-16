/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.extra;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.world.ServerConnectBeginEvent;
import meteordevelopment.meteorclient.systems.profiles.Profile;
import meteordevelopment.meteorclient.systems.profiles.Profiles;
import meteordevelopment.meteorclient.utils.PreInit;
import meteordevelopment.orbit.EventHandler;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Loads multiplayer load-on-join profiles as soon as the connection starts instead of on game join. Servers push
 * resource packs and other configuration before the game join, so a profile that enables a module like ServerSpoof
 * has to be active by then.
 */
public final class ProfileConnectLoader {
    private static boolean loadedForConnection;

    private ProfileConnectLoader() {
    }

    @PreInit
    public static void init() {
        MeteorClient.EVENT_BUS.subscribe(ProfileConnectLoader.class);
    }

    @EventHandler
    private static void onServerConnectBegin(ServerConnectBeginEvent event) {
        loadedForConnection = false;
        if (event.info == null) return;

        // Same key Utils.getWorldName() returns for multiplayer once the connection is up.
        String name = event.info.isRealm() ? "realms" : event.info.ip;

        for (Profile profile : Profiles.get()) {
            if (profile.loadOnJoin.get().contains(name)) {
                profile.load();
                loadedForConnection = true;
            }
        }
    }

    /**
     * Called from the game join handler. Returns true once per multiplayer connection if the profiles were already
     * loaded when it began, so they are not loaded a second time. Singleplayer joins never skip.
     */
    public static boolean consumeLoadedOnConnect() {
        if (mc.isLocalServer()) return false;

        boolean loaded = loadedForConnection;
        loadedForConnection = false;
        return loaded;
    }
}
