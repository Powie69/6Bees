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

import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static powie.sixbees.hud.SixBeesStarscript.setTpFields;

// The request from NCRKit timed out.
// You have to wait 2m 42s to teleport again.

// Wait 27 seconds before requesting this player again.
// ✦ You're now playing on worker-1, hosted on node-15 in us-east.

public class ChatListener {
    private static final Pattern YOU_TO_OTHER_PATTERN = pattern("^Teleporting to (.+?) in (\\d+) seconds\\..*$");
    private static final Pattern OTHER_TO_YOU_PATTERN = pattern("^Request from (.+?) accepted\\. .+? arrives in (\\d+) seconds\\..*$");
    private static final Pattern HOME_TELEPORT_PATTERN = pattern("^Teleporting to (.+?) in (\\d+) seconds\\. \\[Cancel]$");
    private static final Pattern HOTSPOT_TELEPORT_PATTERN = pattern("^Teleporting you to hotspot of (.+?) in (\\d+) seconds\\. \\[Cancel]$");
    private static final Pattern SPAWN_TELEPORT_PATTERN = pattern("^Teleporting to (.+?) in (\\d+)s\\..*$");
    public static final Pattern TPA_CANCEL_PATTERN = pattern("^You cancelled the teleport to (.+)!$");

    private static final List<TeleportHandler> HANDLERS = List.of(
        new TeleportHandler(YOU_TO_OTHER_PATTERN, m -> setTpFields(Integer.parseInt(m.group(2)), m.group(1))),
        new TeleportHandler(OTHER_TO_YOU_PATTERN, m -> setTpFields(Integer.parseInt(m.group(2)), m.group(1))),
        new TeleportHandler(HOME_TELEPORT_PATTERN, m -> setTpFields(Integer.parseInt(m.group(2)), m.group(1))),
        new TeleportHandler(HOTSPOT_TELEPORT_PATTERN, m -> setTpFields(Integer.parseInt(m.group(2)), m.group(1))),
        new TeleportHandler(SPAWN_TELEPORT_PATTERN, m -> setTpFields(Integer.parseInt(m.group(2)), m.group(1))),

        // cancels / failures (fuck these inconsistencies)
        clearOn(TPA_CANCEL_PATTERN),
        clearOn("^Teleport failed.*$"),
        clearOn("^\\S+ cancelled the teleport\\.$"),
        clearOn("^Your pending teleport has been cancelled\\.$"),
        clearOn("^Successfully cancelled your pending teleport request to:.*$"),
        clearOn("^You crouched, so the teleport was cancelled\\..*$"),
        clearOn("^You have no pending teleport requests to cancel!$")
    );

    private boolean active = false;

    public ChatListener() {
        MeteorClient.EVENT_BUS.subscribe(this);
    }

    @EventHandler
    private void onJoinGame(GameJoinedEvent event) {
        if (Checks.is6B6T()) active = true;
    }

    @EventHandler
    private void onLeaveGame(GameLeftEvent event) {
        active = false;
        setTpFields(0, "");
    }

    @EventHandler
    private void onMessageReceive(ReceiveMessageEvent event) {
        if (!active) return;
        String message = event.getMessage().getString();

        for (TeleportHandler handler : HANDLERS) {
            if (handler.tryHandle(message)) return;
        }
    }

    private record TeleportHandler(Pattern pattern, Consumer<Matcher> action) {
        boolean tryHandle(String message) {
            Matcher matcher = pattern.matcher(message);
            if (!matcher.matches()) return false;

            action.accept(matcher);
            return true;
        }
    }

    private static Pattern pattern(String regex) {
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
    }

    private static TeleportHandler clearOn(Pattern pattern) {
        return new TeleportHandler(pattern, _ -> setTpFields(0, ""));
    }

    private static TeleportHandler clearOn(String regex) {
        return clearOn(pattern(regex));
    }
}
