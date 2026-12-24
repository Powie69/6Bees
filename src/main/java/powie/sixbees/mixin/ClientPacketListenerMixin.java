/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.core.Holder;
import net.minecraft.network.Connection;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import powie.sixbees.events.SendCommandEvent;
import powie.sixbees.modules.AntiTinnitus;

import java.util.Optional;
import java.util.function.Consumer;

import static meteordevelopment.meteorclient.MeteorClient.EVENT_BUS;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin extends ClientCommonPacketListenerImpl {

    protected ClientPacketListenerMixin(Minecraft client, Connection connection, CommonListenerCookie connectionState) {
        super(client, connection, connectionState);
    }

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void onSendCommand(String command, CallbackInfo ci, @Local(argsOnly = true) LocalRef<String> commandRef) {
        SendCommandEvent event = EVENT_BUS.post(SendCommandEvent.get(command));

        if (!event.isCancelled()) {
            commandRef.set(event.command);
        } else {
            ci.cancel();
        }
    }

    @WrapOperation(
        method = "handleExplosion",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V",
            ordinal = 0
        )
    )
    private void onExplosionSound(Optional<Holder<SoundEvent>> optional, Consumer<Holder<SoundEvent>> consumer, Operation<Void> original, @Local Vec3 center) {
        AntiTinnitus module = Modules.get().get(AntiTinnitus.class);

        if (!module.isActive() || !module.explosionSound.get()) {
            original.call(optional, consumer);
            return;
        }

        optional.ifPresent(holder -> {
            RandomSource random = minecraft.level.getRandom();
            float pitch = 0.7f * (1.0f + (random.nextFloat() - random.nextFloat()) * 0.2f);
            minecraft.level.playLocalSound(center.x(), center.y(), center.z(), holder.value(), SoundSource.BLOCKS,
                4.0f * module.explosionVolume.get().floatValue(),
                pitch * module.explosionPitch.get().floatValue(), false);
        });
    }

}
