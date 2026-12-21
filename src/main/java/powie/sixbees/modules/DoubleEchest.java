/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import meteordevelopment.meteorclient.events.entity.player.PlaceBlockEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.player.AirPlace;
import meteordevelopment.meteorclient.systems.modules.world.EChestFarmer;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import meteordevelopment.meteorclient.utils.player.SwingMode;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import powie.sixbees.SixBees;
import powie.sixbees.mixin.meteor.AirPlaceAccessor;

import java.util.HashSet;
import java.util.Set;

public class DoubleEchest extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("render");

    private final Setting<PreferredSide> preferredSide = sgGeneral.add(new EnumSetting.Builder<PreferredSide>()
        .name("preferred-side")
        .description("Prioritizes placing the Ender chest on this side relative to your facing direction.")
        .defaultValue(PreferredSide.LEFT)
        .build()
    );

    private final Setting<Boolean> preventDuplicates = sgGeneral.add(new BoolSetting.Builder()
        .name("prevent-duplicates")
        .description("Do nothing if echest is already connected")
        .defaultValue(true)
        .build()
    );

    private final Setting<ActiveWhen> activeWhen = sgGeneral.add(new EnumSetting.Builder<ActiveWhen>()
        .name("active-when")
        .description("Is only active when you meet these requirements.")
        .defaultValue(ActiveWhen.Always)
        .build()
    );

    private final Setting<Boolean> notWhenEchestFarmer = sgGeneral.add(new BoolSetting.Builder()
        .name("not-when-echest-farmer")
        .description("Does not place the extra ender chest when the E-Chest Farmer module is enabled.")
        .defaultValue(true)
        .build()
    );

    // render
    private final Setting<Boolean> ghostBlock = sgRender.add(new BoolSetting.Builder()
        .name("ghost-block")
        .description("Renders a ghost block where the second Ender chest will be placed.")
        .defaultValue(true)
        .build()
    );

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the ghost block is rendered.")
        .defaultValue(ShapeMode.Lines)
        .visible(ghostBlock::get)
        .build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .description("The side color of the ghost block.")
        .defaultValue(new SettingColor(199, 61, 245, 35))
        .visible(() -> ghostBlock.get() && shapeMode.get().sides())
        .build()
    );

    /**
     * @see <a href="https://www.figma.com/colors/electric-purple/">color source</a>
     */
    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color of the ghost block.")
        .defaultValue(new SettingColor(191, 0, 255))
        .visible(() -> ghostBlock.get() && shapeMode.get().lines())
        .build()
    );

    private final Set<BlockPos> autoPlacedPositions = new HashSet<>();
    private final BlockPos.MutableBlockPos proposedPos = new BlockPos.MutableBlockPos(0, Integer.MIN_VALUE, 0);
    private Direction proposedDirection;

    public DoubleEchest() {
        super(SixBees.CATEGORY,
            "double-echest",
            "Automatically creates a double Ender chest when you place one.",
            "double ender chest");
    }

    @Override
    public void onDeactivate() {
        autoPlacedPositions.clear();
        proposedPos.set(0, Integer.MIN_VALUE, 0);
        proposedDirection = null;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        proposedPos.set(0, Integer.MIN_VALUE, 0);
        proposedDirection = null;

        if (!InvUtils.testInHands(
            stack -> Block.byItem(stack.getItem()) instanceof EnderChestBlock)) return;

        HitResult hitResult = mc.hitResult;
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            if (!Modules.get().get(AirPlace.class).isActive()) return;
            hitResult = ((AirPlaceAccessor) Modules.get().get(AirPlace.class)).sixbees$getHitResult();
        }
        if (!(hitResult instanceof BlockHitResult hit)) return;

        BlockPos blockPos = hit.getBlockPos();
        BlockPos firstPos = mc.level.getBlockState(blockPos).canBeReplaced()
            ? blockPos
            : blockPos.relative(hit.getDirection());

        if (!Level.isInSpawnableBounds(firstPos)
            || !mc.level.isUnobstructed(Blocks.ENDER_CHEST.defaultBlockState(), firstPos, CollisionContext.empty()))
            return;

        if ((activeWhen.get() == ActiveWhen.Sneaking && !mc.player.isShiftKeyDown())
            || (activeWhen.get() == ActiveWhen.NotSneaking && mc.player.isShiftKeyDown())) {
            return;
        }

        if (notWhenEchestFarmer.get() && Modules.get().get(EChestFarmer.class).isActive()) return;

        if (preventDuplicates.get()) {
            for (PreferredSide side : PreferredSide.values()) {
                BlockPos checkPos = switch (side) {
                    case LEFT -> firstPos.west();
                    case RIGHT -> firstPos.east();
                    case FRONT -> firstPos.south();
                    case BACK -> firstPos.north();
                };
                if (mc.level.getBlockState(checkPos).getBlock() instanceof EnderChestBlock) return;
            }
        }

        Direction echestFacing = mc.player.getDirection();
        PreferredSide[] sides = PreferredSide.values();
        int startIndex = preferredSide.get().ordinal();

        for (int i = 0; i < sides.length; i++) {
            PreferredSide side = sides[(startIndex + i) % sides.length];

            Direction targetDirection = switch (side) {
                case LEFT -> echestFacing.getCounterClockWise();
                case RIGHT -> echestFacing.getClockWise();
                case FRONT -> echestFacing;
                case BACK -> echestFacing.getOpposite();
            };
            BlockPos targetPos = firstPos.relative(targetDirection);

            if (!PlayerUtils.isWithinReach(targetPos)) continue;
            if (!mc.level.getBlockState(targetPos).canBeReplaced()) continue;
            if (!mc.level.isUnobstructed(Blocks.ENDER_CHEST.defaultBlockState(), targetPos, CollisionContext.empty()))
                continue;

            proposedPos.set(targetPos);
            proposedDirection = targetDirection;
            return;
        }

    }

    @EventHandler
    private void onBlockPlace(PlaceBlockEvent event) {
        if (!(event.block instanceof EnderChestBlock)) return;
        BlockPos blockPos = event.blockPos;
        if (!Level.isInSpawnableBounds(blockPos)) return;
        if (autoPlacedPositions.remove(blockPos)) return;
        if (proposedDirection == null) return;

        BlockPos secondPos = blockPos.relative(proposedDirection);
        autoPlacedPositions.add(secondPos);
        FindItemResult echestItem = InvUtils.findInHotbar(itemStack -> Block.byItem(itemStack.getItem()) instanceof EnderChestBlock);
        if (!echestItem.found()) return;

        InteractionResult result = mc.gameMode.useItemOn(
            mc.player,
            echestItem.getHand(),
            new BlockHitResult(Vec3.atCenterOf(secondPos), Direction.DOWN, secondPos, false));

        if (result instanceof InteractionResult.Success success
            && success.swingSource() == InteractionResult.SwingSource.PREDICTED) {
            SwingMode.of(true).interactSwing(echestItem.getHand());
        }
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!ghostBlock.get() || proposedPos.getY() == Integer.MIN_VALUE) return;
        VoxelShape shape = Blocks.ENDER_CHEST.defaultBlockState()
            .getShape(mc.level, proposedPos, CollisionContext.empty())
            .move(proposedPos);
        event.renderer.box(shape.bounds(), sideColor.get(), lineColor.get(), shapeMode.get(), 0);
    }

    private enum PreferredSide {
        LEFT,
        RIGHT,
        FRONT,
        BACK,
    }

    private enum ActiveWhen {
        Always,
        Sneaking,
        NotSneaking
    }
}
