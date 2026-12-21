/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.mixin.meteor;

import meteordevelopment.meteorclient.systems.modules.player.AirPlace;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AirPlace.class)
public interface AirPlaceAccessor {
    @Accessor("hitResult")
    HitResult sixbees$getHitResult();
}
