/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import meteordevelopment.meteorclient.events.render.RenderBlockEntityEvent;
import meteordevelopment.meteorclient.mixin.BlockEntityRenderStateAccessor;
import meteordevelopment.meteorclient.settings.BlockListSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import powie.sixbees.SixBees;

import java.util.List;

public class NoBlockEntities extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> radius = sgGeneral.add(new IntSetting.Builder()
        .name("render-radius")
        .description("The radius in which the blocks will render.")
        .defaultValue(0)
        .range(0, 128)
        .onChanged(v -> radiusSquared = v * v)
        .build()
    );

    private final Setting<List<Block>> blockEntities = sgGeneral.add(new BlockListSetting.Builder()
        .name("blocks")
        .description("Select which block entities to not render")
        .filter(block -> block instanceof EntityBlock)
        .build()
    );

    int radiusSquared = radius.get() * radius.get();

    public NoBlockEntities() {
        super(SixBees.CATEGORY, "no-block-entities", "Disables rendering for specified block entities. supports radius");
    }

    @EventHandler
    private void onRenderBlockEntity(RenderBlockEntityEvent event) {
        BlockEntityRenderState block = event.blockEntityState;

        if (blockEntities.get().contains(((BlockEntityRenderStateAccessor) event.blockEntityState).meteor$getBlockState().getBlock())) {
            if (PlayerUtils.squaredDistanceTo(block.blockPos) > radiusSquared) event.cancel();
        }
    }
}
