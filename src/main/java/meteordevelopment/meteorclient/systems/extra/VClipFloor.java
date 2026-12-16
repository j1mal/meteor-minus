/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.extra;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Backs {@code .vclip up} and {@code .vclip down}: clips to the nearest spot above or below the player that has a
 * solid floor and two clear, fluid-free blocks, like WorldEdit's ascend/descend.
 */
public final class VClipFloor {
    private static final SimpleCommandExceptionType NO_FLOOR = new SimpleCommandExceptionType(Component.literal("No safe floor found in that direction."));

    private VClipFloor() {
    }

    public static int clip(boolean up) throws CommandSyntaxException {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x = mc.player.getBlockX();
        int z = mc.player.getBlockZ();
        int step = up ? 1 : -1;
        int min = mc.level.getMinY() + 1;
        int max = mc.level.getMaxY() - 1;

        for (int y = mc.player.getBlockY() + step; y >= min && y <= max; y += step) {
            if (isFloor(pos, x, y, z)) {
                sendClip(y - mc.player.getY());
                return Command.SINGLE_SUCCESS;
            }
        }

        throw NO_FLOOR.create();
    }

    private static boolean isFloor(BlockPos.MutableBlockPos pos, int x, int y, int z) {
        return !isClear(pos.set(x, y - 1, z)) && isClear(pos.set(x, y, z)) && isClear(pos.set(x, y + 1, z));
    }

    private static boolean isClear(BlockPos pos) {
        return mc.level.getBlockState(pos).getCollisionShape(mc.level, pos).isEmpty() && mc.level.getFluidState(pos).isEmpty();
    }

    /**
     * Same packet scheme as {@code .vclip <blocks>}: one empty move packet per 10 blocks raises the server's movement
     * allowance, then a single packet carries the actual offset. Beyond 200 blocks a single packet is sent.
     */
    private static void sendClip(double blocks) {
        int packetsRequired = (int) Math.ceil(Math.abs(blocks / 10));
        if (packetsRequired > 20) packetsRequired = 1;

        if (mc.player.isPassenger()) {
            for (int i = 0; i < packetsRequired - 1; i++) {
                mc.player.connection.send(ServerboundMoveVehiclePacket.fromEntity(mc.player.getVehicle()));
            }

            mc.player.getVehicle().setPos(mc.player.getVehicle().getX(), mc.player.getVehicle().getY() + blocks, mc.player.getVehicle().getZ());
            mc.player.connection.send(ServerboundMoveVehiclePacket.fromEntity(mc.player.getVehicle()));
        } else {
            for (int i = 0; i < packetsRequired - 1; i++) {
                mc.player.connection.send(new ServerboundMovePlayerPacket.StatusOnly(true, mc.player.horizontalCollision));
            }

            mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + blocks, mc.player.getZ(), true, mc.player.horizontalCollision));
            mc.player.setPos(mc.player.getX(), mc.player.getY() + blocks, mc.player.getZ());
        }
    }
}
