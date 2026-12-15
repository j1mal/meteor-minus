/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.extra;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.utils.PreInit;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Vanilla servers disconnect a client that sends more than one position-carrying move packet between two
 * {@link ServerboundClientTickEndPacket}s ("Invalid move player packet received"). Modules such as Criticals,
 * Burrow and NoFall send several position packets in one tick, so a tick end is sent between them.
 */
public final class MovePacketGuard {
    private static boolean positionSent;

    private MovePacketGuard() {
    }

    @PreInit
    public static void init() {
        MeteorClient.EVENT_BUS.subscribe(MovePacketGuard.class);
    }

    @EventHandler
    private static void onGameJoined(GameJoinedEvent event) {
        positionSent = false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    private static void onSendPacket(PacketEvent.Send event) {
        if (event.isCancelled()) return;

        if (event.packet instanceof ServerboundClientTickEndPacket) {
            positionSent = false;
        } else if (event.packet instanceof ServerboundMovePlayerPacket packet && packet.hasPosition()) {
            if (positionSent && mc.getConnection() != null) mc.getConnection().send(ServerboundClientTickEndPacket.INSTANCE);
            positionSent = true;
        }
    }
}
