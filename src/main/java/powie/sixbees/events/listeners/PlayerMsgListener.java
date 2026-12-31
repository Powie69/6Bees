/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.events.listeners;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.orbit.EventHandler;
import powie.sixbees.events.PlayerMsgReceivedEvent;

public class PlayerMsgListener implements ServerListener {
    @EventHandler
    private void onMessageReceive(ReceiveMessageEvent event) {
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
