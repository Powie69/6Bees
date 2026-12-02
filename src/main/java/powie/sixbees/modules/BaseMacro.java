/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.tabs.Tabs;
import meteordevelopment.meteorclient.gui.utils.StarscriptTextBoxRenderer;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.MeteorStarscript;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.world.phys.Vec3;
import org.meteordev.starscript.Script;
import powie.sixbees.SixBees;
import powie.sixbees.tabs.BaseTab;
import powie.sixbees.utils.BaseUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.regex.Pattern;

public class BaseMacro extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgEnter = settings.createGroup("Enter");
    private final SettingGroup sgLeave = settings.createGroup("Leave");

    // General
    private final Setting<Integer> checkDelay = sgGeneral.add(new IntSetting.Builder()
        .name("check-delay")
        .description("The delay in ticks to check whether you're inside a base or not")
        .min(1)
        .sliderMax(200)
        .defaultValue(100) // 5 seconds
        .build()
    );

    private final Setting<Integer> intervalDelay = sgGeneral.add(new IntSetting.Builder()
        .name("interval-delay")
        .description("The delay in ticks between each macro execution")
        .min(1)
        .sliderMax(200)
        .defaultValue(20) // 1 second
        .build()
    );

    private final Setting<Boolean> shouldAddToChatHistory = sgGeneral.add(new BoolSetting.Builder()
        .name("add-to-chat-history")
        .description("Whether to add executed commands to chat history")
        .defaultValue(false)
        .build()
    );

    // Enter
    private final List<Script> enterCommandsCompiledList = new ArrayList<>();

    private final Setting<List<String>> enterCommands = sgEnter.add(new StringListSetting.Builder()
        .name("enter-commands")
        .description("The commands to run when you enter a base")
        .defaultValue(List.of("I just entered a base named {sixbees.base}"))
        .onChanged(list -> compileCommands(list, enterCommandsCompiledList))
        .renderer(StarscriptTextBoxRenderer.class)
        .build()
    );

    // Leave
    private final List<Script> leaveCommandsCompiledList = new ArrayList<>();

    private final Setting<List<String>> leaveCommands = sgLeave.add(new StringListSetting.Builder()
        .name("leave-commands")
        .description("The commands to run when you leave a base")
        .defaultValue(List.of("I just left my base"))
        .onChanged(list -> compileCommands(list, leaveCommandsCompiledList))
        .renderer(StarscriptTextBoxRenderer.class)
        .build()
    );

    private final Pattern FOLIA_REGION_CHANGE = Pattern.compile("✦ You're now playing on [\\w-]+, hosted on [\\w-]+ in [\\w-]+\\.");

    private final Queue<Script> commandsToRun = new ArrayDeque<>();
    private int checkDelayAccumulator, intervalDelayAccumulator;
    private boolean isFirstCommand, isCurrentlyInsideOfBase;
    private Vec3 lastPlayerPos;

    public BaseMacro() {
        super(SixBees.CATEGORY, "base-macro", "Runs a macro when you enter and leave a base.");
        compileCommands(enterCommands.get(), enterCommandsCompiledList);
        compileCommands(leaveCommands.get(), leaveCommandsCompiledList);
    }

    @Override
    public void onActivate() {
        if (enterCommands.get().isEmpty() && leaveCommands.get().isEmpty()) {
            error("There's no commands to run.");
            toggle();
        }
        removeEmptyCommands();
    }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WButton button = theme.button("Manage Bases");
        button.action = () -> mc.gui.setScreen(Tabs.get(BaseTab.class).createScreen(GuiThemes.get()));
        return button;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        commandExecution();
        checkBaseOnTick();
    }

    @EventHandler
    private void onGameJoined(GameJoinedEvent event) {
        lastPlayerPos = mc.player.position();
    }

    /**
     * Didn't use accept teleportation as it's too spammy if your rubberbanding<br>
     * still inconsistent for detecting teleports
     */
    @EventHandler
    private void onReceivePacket(PacketEvent.Receive event) {
        if (event.packet instanceof ClientboundRespawnPacket) checkBase();
    }

    @EventHandler
    private void onMessageReceive(ReceiveMessageEvent event) {
        String message = event.getMessage().getString();
        if (FOLIA_REGION_CHANGE.matcher(message).find()) checkBase();
    }

    private void commandExecution() {
        if (commandsToRun.isEmpty()) return;
        if (intervalDelayAccumulator <= intervalDelay.get() && !isFirstCommand) {
            intervalDelayAccumulator++;
            return;
        }

        ChatUtils.sendPlayerMsg(MeteorStarscript.run(commandsToRun.poll()), shouldAddToChatHistory.get());
        isFirstCommand = false;
        intervalDelayAccumulator = 0;
    }

    private void checkBaseOnTick() {
        if (!commandsToRun.isEmpty()) return;
        if (checkDelayAccumulator <= checkDelay.get()) {
            checkDelayAccumulator++;
            return;
        }
        if (lastPlayerPos != null && lastPlayerPos.equals(mc.player.position())) return;
        checkBase();
    }

    private void checkBase() {
        lastPlayerPos = mc.player.position();
        if (isCurrentlyInsideOfBase) {
            if (!BaseUtils.isInBase()) prepareToRun(leaveCommandsCompiledList);
        } else {
            if (BaseUtils.isInBase()) prepareToRun(enterCommandsCompiledList);
        }
        checkDelayAccumulator = 0;
    }

    private void prepareToRun(List<Script> list) {
        isCurrentlyInsideOfBase = !isCurrentlyInsideOfBase;
        if (list.isEmpty()) return;
        commandsToRun.addAll(list);
        isFirstCommand = true;
    }

    private void removeEmptyCommands() {
        if (enterCommands.get().removeIf(String::isBlank)) warning("Removing empty enter commands");
        if (leaveCommands.get().removeIf(String::isBlank)) warning("Removing empty leave commands");
    }

    private void compileCommands(List<String> rawList, List<Script> compiledList) {
        compiledList.clear();

        for (String s : rawList) {
            try {
                compiledList.add(MeteorStarscript.compile(s));
            } catch (Exception e) {
                error("Failed to compile command: " + s);
                disable();
                return;
            }
        }
    }
}
