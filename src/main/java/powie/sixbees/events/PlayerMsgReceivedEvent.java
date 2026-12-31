/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.events;

import meteordevelopment.meteorclient.events.Cancellable;
import net.minecraft.network.chat.Component;

public class PlayerMsgReceivedEvent extends Cancellable {
    private String rawMessage;
    private String prefix;
    private String playerName;
    private String playerRank;
    private String message;
    private Component display;
    private boolean displayModified;

    public static PlayerMsgReceivedEvent get(String rawMessage, Component display) {
        PlayerMsgReceivedEvent event = new PlayerMsgReceivedEvent();
        event.rawMessage = rawMessage;
        event.display = display;

        int arrow = rawMessage.indexOf('»');
        event.prefix = rawMessage.substring(0, arrow).trim();
        event.message = rawMessage.substring(arrow + 1).trim();

        // "[Prime] MaxFonz" / "[🎁 Prime] MaxFonz" -> rank + name
        // "🎁🍰❄🎄 Sc5r" -> name is the trailing token, emoji stay in prefix
        int closeBracket = event.prefix.lastIndexOf(']');
        if (event.prefix.startsWith("[") && closeBracket > 0) {
            event.playerRank = event.prefix.substring(1, closeBracket).trim();
            event.playerName = event.prefix.substring(closeBracket + 1).trim();
        } else {
            int lastSpace = event.prefix.lastIndexOf(' ');
            event.playerName = lastSpace >= 0
                ? event.prefix.substring(lastSpace + 1)
                : event.prefix;
        }
        return event;
    }

    private PlayerMsgReceivedEvent() {
    }

    public String getRawMessage() {
        return rawMessage;
    }

    public String getPrefix() {
        return prefix;
    }

    public String getPlayerName() {
        return playerName;
    }

    /**
     * @return null if no rank is found
     */
    public String getPlayerRank() {
        return playerRank;
    }

    public String getMessage() {
        return message;
    }

    public Component getDisplay() {
        return display;
    }

    public void setDisplay(Component display) {
        this.display = display;
        this.displayModified = true;
    }

    public boolean isDisplayModified() {
        return displayModified;
    }
}
