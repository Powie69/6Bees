/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.mixin.meteor;

import meteordevelopment.meteorclient.systems.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import powie.sixbees.utils.GlobalSettings;

@Mixin(Config.class)
public class ConfigMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void sixbees$registerSettings(CallbackInfo ci) {
        GlobalSettings.registerInto((Config) (Object) this);
    }
}
