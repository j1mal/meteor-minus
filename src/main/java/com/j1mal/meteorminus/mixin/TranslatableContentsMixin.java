/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package com.j1mal.meteorminus.mixin;

import com.j1mal.meteorminus.utils.MeteorKeyGuard;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(TranslatableContents.class)
public abstract class TranslatableContentsMixin {
    @Inject(method = "visit(Lnet/minecraft/network/chat/FormattedText$ContentConsumer;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private <T> void meteorMinus$hideMeteorKey(FormattedText.ContentConsumer<T> consumer, CallbackInfoReturnable<Optional<T>> cir) {
        TranslatableContents self = (TranslatableContents) (Object) this;
        if (MeteorKeyGuard.isActive() && MeteorKeyGuard.isMeteorKey(self.getKey())) {
            cir.setReturnValue(consumer.accept(meteorMinus$untranslated(self)));
        }
    }

    @Inject(method = "visit(Lnet/minecraft/network/chat/FormattedText$StyledContentConsumer;Lnet/minecraft/network/chat/Style;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private <T> void meteorMinus$hideMeteorKeyStyled(FormattedText.StyledContentConsumer<T> consumer, Style style, CallbackInfoReturnable<Optional<T>> cir) {
        TranslatableContents self = (TranslatableContents) (Object) this;
        if (MeteorKeyGuard.isActive() && MeteorKeyGuard.isMeteorKey(self.getKey())) {
            cir.setReturnValue(consumer.accept(style, meteorMinus$untranslated(self)));
        }
    }

    // Matches vanilla's output for a key that no installed mod defines.
    private static String meteorMinus$untranslated(TranslatableContents contents) {
        return contents.getFallback() != null ? contents.getFallback() : contents.getKey();
    }
}
