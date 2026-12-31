/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import meteordevelopment.meteorclient.events.entity.*;
import meteordevelopment.meteorclient.events.entity.player.*;
import meteordevelopment.meteorclient.events.game.*;
import meteordevelopment.meteorclient.events.meteor.*;
import meteordevelopment.meteorclient.events.packets.ContainerSlotUpdateEvent;
import meteordevelopment.meteorclient.events.packets.InventoryEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.packets.PlaySoundPacketEvent;
import meteordevelopment.meteorclient.events.render.*;
import meteordevelopment.meteorclient.events.world.*;
import meteordevelopment.meteorclient.renderer.Renderer3D;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.waypoints.Waypoint;
import meteordevelopment.meteorclient.systems.waypoints.events.WaypointAddedEvent;
import meteordevelopment.meteorclient.systems.waypoints.events.WaypointRemovedEvent;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import powie.sixbees.SixBees;
import powie.sixbees.events.PlayerMsgReceivedEvent;
import powie.sixbees.events.SendCommandEvent;

import java.net.InetSocketAddress;
import java.util.Iterator;
import java.util.List;

public class Debugger extends Module {
    public Debugger() {
        super(SixBees.CATEGORY, "debugger", "Handles every Meteor event so you can set breakpoints in the handlers.");
    }

    // entity/player

    @EventHandler
    private void onEntityAttack(AttackEntityEvent event) {
        Entity entity = event.entity;
    }

    @EventHandler
    private void onCooldownBreakingBlock(BlockBreakingCooldownEvent event) {
        int cooldown = event.cooldown;
    }

    @EventHandler
    private void onBlockBreak(BreakBlockEvent event) {
        BlockPos blockPos = event.blockPos;
    }

    @EventHandler
    private void onFluidOnWalkCan(CanWalkOnFluidEvent event) {
        FluidState fluidState = event.fluidState;
        boolean walkOnFluid = event.walkOnFluid;
    }

    @EventHandler
    private void onLedgeAtClip(ClipAtLedgeEvent event) {
        boolean set = event.isSet();
        boolean clip = event.isClip();
    }

    @EventHandler
    private void onAttackDo(DoAttackEvent event) {
        // no fields
    }

    @EventHandler
    private void onUseItemDo(DoItemUseEvent event) {
        // no fields
    }

    @EventHandler
    private void onItemUsingFinish(FinishUsingItemEvent event) {
        ItemStack itemStack = event.itemStack;
    }

    @EventHandler
    private void onBlockInteract(InteractBlockEvent event) {
        InteractionHand hand = event.hand;
        BlockHitResult result = event.result;
    }

    @EventHandler
    private void onEntityInteract(InteractEntityEvent event) {
        Entity entity = event.entity;
        InteractionHand hand = event.hand;
    }

    @EventHandler
    private void onItemInteract(InteractItemEvent event) {
        InteractionHand hand = event.hand;
        InteractionResult toReturn = event.toReturn;
    }

    @EventHandler
    private void onTargetCrosshairUseItem(ItemUseCrosshairTargetEvent event) {
        HitResult target = event.target;
    }

    @EventHandler
    private void onMultiplierVelocityJump(JumpVelocityMultiplierEvent event) {
        float multiplier = event.multiplier;
    }

    @EventHandler
    private void onItemsPick(PickItemsEvent event) {
        ItemStack itemStack = event.itemStack;
        int count = event.count;
    }

    @EventHandler
    private void onBlockPlace(PlaceBlockEvent event) {
        BlockPos blockPos = event.blockPos;
        Block block = event.block;
    }

    @EventHandler
    private void onMovePlayer(PlayerMoveEvent event) {
        MoverType type = event.type;
        Vec3 movement = event.movement;
    }

    @EventHandler
    private void onMovementTickPlayer(PlayerTickMovementEvent event) {
        // no fields
    }

    @EventHandler
    private void onSendMovementPacketsPre(SendMovementPacketsEvent.Pre event) {
        // no fields
    }

    @EventHandler
    private void onSendMovementPacketsPost(SendMovementPacketsEvent.Post event) {
        // no fields
    }

    @EventHandler
    private void onBlockBreakingStart(StartBreakingBlockEvent event) {
        BlockPos blockPos = event.blockPos;
        Direction direction = event.direction;
    }

    @EventHandler
    private void onItemUsingStopped(StoppedUsingItemEvent event) {
        ItemStack itemStack = event.itemStack;
    }


    // entity

    @EventHandler
    private void onMoveBoat(BoatMoveEvent event) {
        AbstractBoat boat = event.boat;
    }

    @EventHandler
    private void onItemsDrop(DropItemsEvent event) {
        ItemStack itemStack = event.itemStack;
    }

    @EventHandler
    private void onAddedEntity(EntityAddedEvent event) {
        Entity entity = event.entity;
    }

    @EventHandler
    private void onDestroyEntity(EntityDestroyEvent event) {
        Entity entity = event.entity;
    }

    @EventHandler
    private void onMoveEntity(EntityMoveEvent event) {
        Entity entity = event.entity;
        Vec3 movement = event.movement;
    }

    @EventHandler
    private void onRemovedEntity(EntityRemovedEvent event) {
        Entity entity = event.entity;
    }


    // game

    @EventHandler
    private void onPerspectiveChange(ChangePerspectiveEvent event) {
        CameraType perspective = event.perspective;
    }

    @EventHandler
    private void onJoinedGame(GameJoinedEvent event) {
        // no fields
    }

    @EventHandler
    private void onLeftGame(GameLeftEvent event) {
        // no fields
    }

    @EventHandler
    private void onTooltipStackItem(ItemStackTooltipEvent event) {
        List<Component> list = event.list();
        ItemStack itemStack = event.itemStack();
    }

    @EventHandler
    private void onScreenOpen(OpenScreenEvent event) {
        Screen screen = event.screen;
    }

    @EventHandler
    private void onMessageReceive(ReceiveMessageEvent event) {
        int id = event.id;
        Component message = event.getMessage();
        GuiMessageTag indicator = event.getIndicator();
        boolean modified = event.isModified();
    }

    @EventHandler
    private void onChangedResolution(ResolutionChangedEvent event) {
        // no fields
    }

    @EventHandler
    private void onReloadedPacksResource(ResourcePacksReloadedEvent event) {
        // no fields
    }

    @EventHandler
    private void onMessageSend(SendMessageEvent event) {
        String message = event.message;
    }


    // meteor

    @EventHandler
    private void onChangedModulesActive(ActiveModulesChangedEvent event) {
        // no fields
    }

    @EventHandler
    private void onTypedChar(CharTypedEvent event) {
        char c = event.c;
    }

    @EventHandler
    private void onChangedFontCustom(CustomFontChangedEvent event) {
        // no fields
    }

    @EventHandler
    private void onInputKey(KeyInputEvent event) {
        KeyEvent input = event.input;
        KeyAction action = event.action;
    }

    @EventHandler
    private void onChangedBindModule(ModuleBindChangedEvent event) {
        Module module = event.module;
    }

    @EventHandler
    private void onClickMouse(MouseClickEvent event) {
        MouseButtonEvent click = event.click;
        MouseButtonInfo input = event.input;
        KeyAction action = event.action;
    }

    @EventHandler
    private void onScrollMouse(MouseScrollEvent event) {
        double value = event.value;
    }


    // packets

    @EventHandler
    private void onUpdateSlotContainer(ContainerSlotUpdateEvent event) {
        ClientboundContainerSetSlotPacket packet = event.packet;
    }

    @EventHandler
    private void onInventory(InventoryEvent event) {
        ClientboundContainerSetContentPacket packet = event.packet;
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        Packet<?> packet = event.packet;
        Connection connection = event.connection;
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        Packet<?> packet = event.packet;
        Connection connection = event.connection;
    }

    @EventHandler
    private void onPacketSent(PacketEvent.Sent event) {
        Packet<?> packet = event.packet;
        Connection connection = event.connection;
    }

    @EventHandler
    private void onPacketSoundPlay(PlaySoundPacketEvent event) {
        ClientboundSoundPacket packet = event.packet;
    }


    // render

    @EventHandler
    private void onTransformationApply(ApplyTransformationEvent event) {
        ItemTransform transformation = event.transformation;
        boolean leftHanded = event.leftHanded;
    }

    @EventHandler
    private void onRenderArm(ArmRenderEvent event) {
        PoseStack matrix = event.matrix;
        InteractionHand hand = event.hand;
    }

    @EventHandler
    private void onFovGet(GetFovEvent event) {
        float fov = event.fov;
    }

    @EventHandler
    private void onRendererItemHeld(HeldItemRendererEvent event) {
        InteractionHand hand = event.hand;
        PoseStack matrix = event.matrix;
    }

    @EventHandler
    private void on2DRender(Render2DEvent event) {
        GuiGraphicsExtractor graphics = event.graphics;
        int screenWidth = event.screenWidth;
        int screenHeight = event.screenHeight;
        double frameTime = event.frameTime;
        float tickDelta = event.tickDelta;
    }

    @EventHandler
    private void on3DRender(Render3DEvent event) {
        PoseStack matrices = event.matrices;
        Renderer3D renderer = event.renderer;
        Renderer3D depthRenderer = event.depthRenderer;
        double frameTime = event.frameTime;
        float tickDelta = event.tickDelta;
        double offsetX = event.offsetX;
        double offsetY = event.offsetY;
        double offsetZ = event.offsetZ;
    }

    @EventHandler
    private void onWorldAfterRender(RenderAfterWorldEvent event) {
        // no fields
    }

    @EventHandler
    private void onEntityBlockRender(RenderBlockEntityEvent event) {
        BlockEntityRenderState blockEntityState = event.blockEntityState;
    }

    @EventHandler
    private void onRenderBossBarBossText(RenderBossBarEvent.BossText event) {
        LerpingBossEvent bossBar = event.bossBar;
        Component name = event.name;
    }

    @EventHandler
    private void onRenderBossBarBossSpacing(RenderBossBarEvent.BossSpacing event) {
        int spacing = event.spacing;
    }

    @EventHandler
    private void onRenderBossBarBossIterator(RenderBossBarEvent.BossIterator event) {
        Iterator<LerpingBossEvent> iterator = event.iterator;
    }

    @EventHandler
    private void onEntityItemRender(RenderItemEntityEvent event) {
        ItemEntity itemEntity = event.itemEntity;
        ItemEntityRenderState renderState = event.renderState;
        float tickDelta = event.tickDelta;
        PoseStack matrixStack = event.matrixStack;
        int light = event.light;
        ItemModelResolver itemModelManager = event.itemModelManager;
        SubmitNodeCollector renderCommandQueue = event.renderCommandQueue;
    }

    @EventHandler
    private void onDataTooltip(TooltipDataEvent event) {
        TooltipComponent tooltipData = event.tooltipData;
        ItemStack itemStack = event.itemStack;
    }


    // world

    @EventHandler
    private void onOcclusionAmbient(AmbientOcclusionEvent event) {
        float lightLevel = event.lightLevel;
    }

    @EventHandler
    private void onActivateBlock(BlockActivateEvent event) {
        BlockState blockState = event.blockState;
    }

    @EventHandler
    private void onUpdateBlock(BlockUpdateEvent event) {
        BlockPos pos = event.pos;
        BlockState oldState = event.oldState;
        BlockState newState = event.newState;
    }

    @EventHandler
    private void onDataChunk(ChunkDataEvent event) {
        LevelChunk chunk = event.chunk();
    }

    @EventHandler
    private void onOcclusionChunk(ChunkOcclusionEvent event) {
        // no fields
    }

    @EventHandler
    private void onShapeCollision(CollisionShapeEvent event) {
        BlockState state = event.state;
        BlockPos pos = event.pos;
        VoxelShape shape = event.shape;
    }

    @EventHandler
    private void onParticle(ParticleEvent event) {
        ParticleOptions particle = event.particle;
    }

    @EventHandler
    private void onSoundPlay(PlaySoundEvent event) {
        SoundInstance sound = event.sound;
    }

    @EventHandler
    private void onBeginConnectServer(ServerConnectBeginEvent event) {
        ServerAddress address = event.address;
        ServerData info = event.info;
    }

    @EventHandler
    private void onEndConnectServer(ServerConnectEndEvent event) {
        InetSocketAddress address = event.address;
    }

    @EventHandler
    private void onTickPre(TickEvent.Pre event) {
        // no fields
    }

    @EventHandler
    private void onTickPost(TickEvent.Post event) {
        // no fields
    }

    // systems/waypoints
    @EventHandler
    private void onAddedWaypoint(WaypointAddedEvent event) {
        Waypoint waypoint = event.waypoint();
    }

    @EventHandler
    private void onRemovedWaypoint(WaypointRemovedEvent event) {
        Waypoint waypoint = event.waypoint();
    }

    // custom
    @EventHandler
    private void onSendCommand(SendCommandEvent event) {
        String command = event.command;
    }

    @EventHandler
    private void onPlayerMsgReceived(PlayerMsgReceivedEvent event) {
        String rawMessage = event.getRawMessage();
        String prefix = event.getPrefix();
        String playerName = event.getPlayerName();
        String playerRank = event.getPlayerRank();
        String message = event.getMessage();
        Component display = event.getDisplay();
    }
}
