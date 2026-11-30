/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import powie.sixbees.SixBees;
import powie.sixbees.utils.BaseUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TpTweaks extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgBase = settings.createGroup("While inside base");

    private final Setting<Boolean> autoCancelPreviousTpa = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-cancel-previous-tpa")
        .description("Automatically cancel previous TPA when a new one is sent")
        .defaultValue(true)
        .build()
    );

    // sgBase
    private final Setting<AutoDeny> autoDeny = sgBase.add(new EnumSetting.Builder<AutoDeny>()
        .name("auto-deny")
        .description("Automatically deny TPA requests from specific players while in base")
        .defaultValue(AutoDeny.NO_ONE)
        .build()
    );

    // stupid 2 space inconsistency
    // TPA_CANCEL_PATTERN has Duplicate in ChatListener
    private static final Pattern TPA_CANCEL_PATTERN = Pattern.compile("^You cancelled the teleport to (.+)!$");
    private static final String NO_TP_TO_CANCEL_PATTERN = "There is no teleport to cancel!";
    private static final Pattern TPA_REQUEST_PATTERN = Pattern.compile("^(.+) wants to teleport to you\\.$");

    // there inst even a message that says your request expired
    private boolean blockNextCancelMessage;
    private String pendingTpaCommand;
    private boolean pendingTpaCancelSent;
    private boolean resendingTpa;

    public TpTweaks() {
        super(SixBees.CATEGORY, "tp-tweaks", "TP related utilities");
    }

    @Override
    public void onDeactivate() {
        blockNextCancelMessage = false;
        pendingTpaCommand = null;
        pendingTpaCancelSent = false;
    }

    @EventHandler(priority = EventPriority.HIGH)
    private void onMessageReceive(ReceiveMessageEvent event) {
        String message = event.getMessage().getString();

        if (blockCancelMessage(message)) {
            event.cancel();
            return;
        }
        handleAutoDeny(message);
    }

    /**
     * SendCommandEvent not used here for what I assume to be race condition issues.<br>
     * If y'all know why SendCommandEvent doesn't work please let me know.<br><br>
     *
     * also there's still some desync issues (tpa getting canceled after tpa'ing to correct player)
     * hopefully this fixes it
     * @author Powie69
     */
    @EventHandler
    private void onSendPacket(PacketEvent.Send event) {
        if (resendingTpa) return;
        if (!(event.packet instanceof ServerboundChatCommandPacket(String command))) return;
        if (!autoCancelPreviousTpa.get() || !command.startsWith("tpa")) return;

        event.cancel();
        pendingTpaCommand = command;
        pendingTpaCancelSent = false;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (pendingTpaCommand == null) return;

        if (!pendingTpaCancelSent) {
            pendingTpaCancelSent = true;
            blockNextCancelMessage = true;
            ChatUtils.sendPlayerMsg("/tpcancel", false);
            return;
        }

        String command = pendingTpaCommand;
        pendingTpaCommand = null;
        pendingTpaCancelSent = false;
        resendingTpa = true;
        ChatUtils.sendPlayerMsg("/" + command, false);
        resendingTpa = false;
    }

    private boolean blockCancelMessage(String message) {
        if (!autoCancelPreviousTpa.get() || !blockNextCancelMessage) return false;
        Matcher matcher = TPA_CANCEL_PATTERN.matcher(message);
        if (!matcher.matches() && !message.equalsIgnoreCase(NO_TP_TO_CANCEL_PATTERN)) return false;
        blockNextCancelMessage = false;
        return true;
    }

    private void handleAutoDeny(String message) {
        if (autoDeny.get() == AutoDeny.NO_ONE) return;
        Matcher matcher = TPA_REQUEST_PATTERN.matcher(message);
        if (!matcher.matches() || !BaseUtils.isInBase()) return;
        String senderString = matcher.group(1);
        PlayerInfo sender = mc.getConnection().getPlayerInfo(senderString);
        if (sender == null) return;

        switch (autoDeny.get()) {
            case EVERYONE -> sendDenyCommand(senderString);
            case NON_FRIENDS -> {
                if (Friends.get().isFriend(sender)) return;
                sendDenyCommand(senderString);
            }
            case FRIENDS -> {
                if (!Friends.get().isFriend(sender)) return;
                sendDenyCommand(senderString);
            }
            case null, default -> throw new IllegalStateException("Invalid AutoDeny value: " + autoDeny.get());
        }
    }

    private void sendDenyCommand(String sender) {
        ChatUtils.sendPlayerMsg("/tpn " + sender, false);
    }

    private enum AutoDeny {
        EVERYONE("Everyone"),
        NON_FRIENDS("Non Friends"),
        FRIENDS("Friends"),
        NO_ONE("No one");

        private final String label;

        AutoDeny(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
