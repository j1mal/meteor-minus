/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.mixin;

import com.j1mal.meteorminus.utils.MeteorKeyGuard;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.KeybindContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(KeybindContents.class)
public abstract class KeybindContentsMixin {
    @Inject(method = "visit(Lnet/minecraft/network/chat/FormattedText$ContentConsumer;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private <T> void meteorMinus$hideMeteorKeybind(FormattedText.ContentConsumer<T> consumer, CallbackInfoReturnable<Optional<T>> cir) {
        KeybindContents self = (KeybindContents) (Object) this;
        if (MeteorKeyGuard.isActive() && MeteorKeyGuard.isMeteorKey(self.getName())) {
            cir.setReturnValue(consumer.accept(self.getName()));
        }
    }

    @Inject(method = "visit(Lnet/minecraft/network/chat/FormattedText$StyledContentConsumer;Lnet/minecraft/network/chat/Style;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private <T> void meteorMinus$hideMeteorKeybindStyled(FormattedText.StyledContentConsumer<T> consumer, Style style, CallbackInfoReturnable<Optional<T>> cir) {
        KeybindContents self = (KeybindContents) (Object) this;
        if (MeteorKeyGuard.isActive() && MeteorKeyGuard.isMeteorKey(self.getName())) {
            cir.setReturnValue(consumer.accept(style, self.getName()));
        }
    }
}
