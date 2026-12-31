/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.events.listeners;

import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.orbit.EventHandler;
import powie.sixbees.utils.Checks;

import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.EVENT_BUS;
import static powie.sixbees.SixBees.LOG;

public class ListenerManager {
    private final List<ServerListener> listeners = List.of(
        new PlayerMsgListener(),
        new TeleportMsgListener()
    );

    private boolean subscribed = false;

    public ListenerManager() {
        EVENT_BUS.subscribe(this);
    }

    @EventHandler
    private void onJoinGame(GameJoinedEvent event) {
        if (!Checks.is6B6T()) return;
        if (subscribed) {
            LOG.error("Listeners already subscribed on join, missed a leave event?");
            return;
        }
        listeners.forEach(EVENT_BUS::subscribe);
        subscribed = true;
    }

    @EventHandler
    private void onLeftGame(GameLeftEvent event) {
        listeners.forEach(listener -> {
            EVENT_BUS.unsubscribe(listener);
            listener.onLeave();
        });
        subscribed = false;
    }
}
