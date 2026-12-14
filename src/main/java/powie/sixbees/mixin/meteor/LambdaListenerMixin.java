/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.mixin.meteor;

import meteordevelopment.orbit.EventPriority;
import meteordevelopment.orbit.listeners.LambdaListener;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

/**
 * Force BetterChat's handler to run last. Its message edits break our event listeners.
 */
@Mixin(LambdaListener.class)
public class LambdaListenerMixin {
    @Final
    @Shadow
    @Mutable
    private int priority;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void sixbees$lowerBetterChatPriority(LambdaListener.Factory factory, Class<?> klass, Object object, Method method, CallbackInfo ci) {
        if ("meteordevelopment.meteorclient.systems.modules.misc.BetterChat".equals(method.getDeclaringClass().getName())
            && "onMessageReceive".equals(method.getName())) {
            this.priority = EventPriority.LOW;
        }
    }
}
