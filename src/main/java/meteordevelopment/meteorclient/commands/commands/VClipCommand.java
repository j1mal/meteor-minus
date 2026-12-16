/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.commands.commands;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
// [Meteor-] start
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
// [Meteor-] end
import meteordevelopment.meteorclient.commands.Command;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
// [Meteor-] start
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
// [Meteor-] end
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;

public class VClipCommand extends Command {
    // [Meteor-] start
    private static final SimpleCommandExceptionType NO_FLOOR = new SimpleCommandExceptionType(Component.literal("No safe floor found in that direction."));
    // [Meteor-] end

    public VClipCommand() {
        super("vclip", "Lets you clip through blocks vertically.");
    }

    @Override
    public void build(LiteralArgumentBuilder<ClientSuggestionProvider> builder) {
        // [Meteor-] start
        builder.then(literal("up").executes(context -> clipToFloor(true)));
        builder.then(literal("down").executes(context -> clipToFloor(false)));

        builder.then(argument("blocks", DoubleArgumentType.doubleArg()).executes(context -> {
            clip(context.getArgument("blocks", Double.class));
            return SINGLE_SUCCESS;
        }));
    }

    private int clipToFloor(boolean up) throws CommandSyntaxException {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x = mc.player.getBlockX();
        int z = mc.player.getBlockZ();
        int step = up ? 1 : -1;
        int min = mc.level.getMinY() + 1;
        int max = mc.level.getMaxY() - 1;

        for (int y = mc.player.getBlockY() + step; y >= min && y <= max; y += step) {
            if (isFloor(pos, x, y, z)) {
                clip(y - mc.player.getY());
                return SINGLE_SUCCESS;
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

    private void clip(double blocks) {
        // [Meteor-] end
        // Implementation of "PaperClip" aka "TPX" aka "VaultClip" into vclip
        // Allows you to teleport up to 200 blocks in one go (as you can send 20 move packets per tick)
        // Paper allows you to teleport 10 blocks for each move packet you send in that tick
        // Video explanation by LiveOverflow: https://www.youtube.com/watch?v=3HSnDsfkJT8
        int packetsRequired = (int) Math.ceil(Math.abs(blocks / 10));

        if (packetsRequired > 20) {
            // Wouldn't work on paper anyway.
            // Some servers don't have a vertical limit, so if it is more than 200 blocks, just use a "normal" tp
            // This makes it, so you don't get kicked for sending too many packets
            packetsRequired = 1;
        }

        if (mc.player.isPassenger()) {
            // Vehicle version
            // For each 10 blocks, send a vehicle move packet with no delta
            for (int packetNumber = 0; packetNumber < (packetsRequired - 1); packetNumber++) {
                mc.player.connection.send(ServerboundMoveVehiclePacket.fromEntity(mc.player.getVehicle()));
            }
            // Now send the final vehicle move packet
            mc.player.getVehicle().setPos(mc.player.getVehicle().getX(), mc.player.getVehicle().getY() + blocks, mc.player.getVehicle().getZ());
            mc.player.connection.send(ServerboundMoveVehiclePacket.fromEntity(mc.player.getVehicle()));
        } else {
            // No vehicle version
            // For each 10 blocks, send a player move packet with no delta
            for (int packetNumber = 0; packetNumber < (packetsRequired - 1); packetNumber++) {
                mc.player.connection.send(new ServerboundMovePlayerPacket.StatusOnly(true, mc.player.horizontalCollision));
            }
            // Now send the final player move packet
            mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + blocks, mc.player.getZ(), true, mc.player.horizontalCollision));
            mc.player.setPos(mc.player.getX(), mc.player.getY() + blocks, mc.player.getZ());
        }
    }
}
