/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.allay.Allay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Allay.class)
public interface AllayAccessor {
    @Accessor("DATA_CAN_DUPLICATE")
    static EntityDataAccessor<Boolean> meteorMinus$getDataCanDuplicate() {
        throw new AssertionError();
    }
}
