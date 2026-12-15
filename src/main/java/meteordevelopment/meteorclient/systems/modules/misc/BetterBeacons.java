/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.modules.misc;

// [Meteor-] start
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
// [Meteor-] end
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
// [Meteor-] start
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
// [Meteor-] end

public class BetterBeacons extends Module {
    // [Meteor-] start
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> blockInvalid = sgGeneral.add(new BoolSetting.Builder()
        .name("block-invalid")
        .description("Doesn't send effect combinations the beacon's level doesn't allow, since vanilla servers disconnect you for them.")
        .defaultValue(true)
        .build()
    );
    // [Meteor-] end

    public BetterBeacons() {
        super(Categories.Misc, "better-beacons", "Select effects unaffected by beacon level.");
    }

    // [Meteor-] start
    @EventHandler
    private void onSendPacket(PacketEvent.Send event) {
        if (!blockInvalid.get() || !(event.packet instanceof ServerboundSetBeaconPacket packet)) return;
        if (!(mc.player.containerMenu instanceof BeaconMenu menu)) return;

        int levels = menu.getLevels();
        if (BeaconBlockEntity.validateEffects(packet.primary().orElse(null), packet.secondary().orElse(null), levels)) return;

        event.cancel();
        error("A level %d beacon can't apply that effect combination.", levels);
    }
    // [Meteor-] end
}
