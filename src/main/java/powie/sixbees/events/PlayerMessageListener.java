/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.events;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.orbit.EventHandler;
import powie.sixbees.utils.Checks;

public class PlayerMessageListener {
    private boolean active = false;

    public PlayerMessageListener() {
        MeteorClient.EVENT_BUS.subscribe(this);
    }

    @EventHandler
    private void onJoinGame(GameJoinedEvent event) {
        if (Checks.is6B6T()) active = true;
    }

    @EventHandler
    private void onLeaveGame(GameLeftEvent event) {
        active = false;
    }

    @EventHandler
    private void onMessageReceive(ReceiveMessageEvent event) {
        if (!active) return;

        String message = event.getMessage().getString();
        if (!message.contains("»")) return;

        PlayerMsgReceivedEvent playerEvent = PlayerMsgReceivedEvent.get(message, event.getMessage());
        if (playerEvent.getPlayerName().isEmpty()) return;

        MeteorClient.EVENT_BUS.post(playerEvent);

        if (playerEvent.isCancelled()) {
            event.cancel();
            return;
        }
        if (playerEvent.isDisplayModified()) {
            event.setMessage(playerEvent.getDisplay());
        }
    }
}
