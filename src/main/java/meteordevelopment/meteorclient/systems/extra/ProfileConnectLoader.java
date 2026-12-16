/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.extra;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.world.ServerConnectBeginEvent;
import meteordevelopment.meteorclient.systems.profiles.Profile;
import meteordevelopment.meteorclient.systems.profiles.Profiles;
import meteordevelopment.meteorclient.systems.waypoints.Waypoints;
import meteordevelopment.meteorclient.utils.PreInit;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;

import java.util.ArrayList;
import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Loads multiplayer load-on-join profiles as soon as the connection starts instead of on game join. Servers push
 * resource packs and other configuration before the game join, so a profile that enables a module like ServerSpoof
 * has to be active by then.
 */
public final class ProfileConnectLoader {
    private static final List<Profile> connectProfiles = new ArrayList<>();

    private ProfileConnectLoader() {
    }

    @PreInit
    public static void init() {
        MeteorClient.EVENT_BUS.subscribe(ProfileConnectLoader.class);
    }

    @EventHandler
    private static void onServerConnectBegin(ServerConnectBeginEvent event) {
        connectProfiles.clear();
        if (event.info == null) return;

        // Same key Utils.getWorldName() returns for multiplayer once the connection is up.
        String name = event.info.isRealm() ? "realms" : event.info.ip;

        for (Profile profile : Profiles.get()) {
            if (profile.loadOnJoin.get().contains(name)) {
                profile.load();
                connectProfiles.add(profile);
            }
        }
    }

    /**
     * Waypoints are stored per world and cannot load before the world exists, so the profile's waypoints are loaded
     * here instead, after Waypoints has loaded the world's own list on join.
     */
    @EventHandler(priority = EventPriority.LOW)
    private static void onGameJoined(GameJoinedEvent event) {
        if (!mc.isLocalServer()) {
            for (Profile profile : connectProfiles) {
                if (profile.waypoints.get()) Waypoints.get().load(profile.getFile());
            }
        }

        connectProfiles.clear();
    }

    /**
     * Called from the profiles' game join handler: true when this multiplayer connection already loaded its profiles,
     * so they are not loaded a second time. Singleplayer joins never skip.
     */
    public static boolean loadedOnConnect() {
        return !mc.isLocalServer() && !connectProfiles.isEmpty();
    }
}
