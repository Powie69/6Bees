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
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import powie.sixbees.SixBees;
import powie.sixbees.utils.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import static powie.sixbees.utils.Checks.is6B6T;

public class AutoWhisper extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgKeyword = settings.createGroup("Keywords");
    private final SettingGroup sgMessageToSend = settings.createGroup("Messages");
    private final SettingGroup sgIgnoredPlayers = settings.createGroup("Ignored players");

    private final Setting<Integer> cooldown = sgGeneral.add(new IntSetting.Builder()
        .name("cooldown")
        .description("(Not recommended to modify. only use if you have issues)\nThe cooldown of messages being send in ticks")
        .defaultValue(60) // 3 seconds
        .min(1)
        .sliderMax(100)
        .build()
    );

    private final Setting<keywordType> mode = sgKeyword.add(new EnumSetting.Builder<keywordType>()
        .name("mode")
        .description("""
            - Simple: Matches the keyword as a substring (e.g., 'apple' finds 'pineapple') (case-insensitive).
            - Regex:  Matches the keyword using regex
            """)
        .defaultValue(keywordType.SIMPLE)
        .build()
    );

    private final Setting<List<String>> keyword = sgKeyword.add(new StringListSetting.Builder()
        .name("keyword")
        .description("The keyword to trigger the whisper.")
        .defaultValue(List.of("kit"))
        .visible(() -> mode.get() == keywordType.SIMPLE)
        .build()
    );

    private final Setting<List<String>> keywordRegex = sgKeyword.add(new StringListSetting.Builder()
        .name("keyword")
        .description("The keyword to trigger the whisper. (regex mode)")
        .defaultValue(List.of("kit"))
        .visible(() -> mode.get() == keywordType.REGEX)
        .onChanged(_ -> compileKeywordRegexList())
        .build()
    );

    private final Setting<List<String>> messageToSend = sgMessageToSend.add(new StringListSetting.Builder()
            .name("message")
            .description("The list of possible messages to whisper. (randomly selected)")
            .defaultValue(List.of("Get kits at discord.gg/link"))
//        .onChanged(_ -> validateMessageToSend())
            .build()
    );

    private final Setting<List<String>> ignoredPlayers = sgIgnoredPlayers.add(new StringListSetting.Builder()
        .name("ignore-player")
        .description("Will not whisper to these players\nRecommended to add bots")
        .build()
    );

    private final Queue<String> messagesQueue = new ArrayDeque<>();
    private final List<Pattern> keywordRegexList = new ArrayList<>();

    private int messageCooldown = 0;

    public AutoWhisper() {
        super(SixBees.CATEGORY, "auto-whisper", "Automatically whispers a message to someone whenever they say a specified keyword");
        compileKeywordRegexList();
    }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        return theme.label("Might get you /ignored\nUse responsibly");
    }

    @Override
    public void onActivate() {
        if (messageToSend.get().isEmpty()) {
            error("There are no specified messages to send!");
            toggle();
        }
        validateMessageToSend();
        if (!is6B6T()) {
            error("This module is only compatible with 6B6T");
            toggle();
        }
    }

    @EventHandler
    private void onMessageReceive(ReceiveMessageEvent event) {
        String unparsedMessage = event.getMessage().getString();
        if (!unparsedMessage.contains("»")) return;

        String message = StringUtils.parsePlayerMessage(unparsedMessage).toLowerCase();
        String name = StringUtils.parsePlayerName(unparsedMessage);

        if (ignoredPlayers.get().contains(name) || mc.player.getName().equals(name)) return;
        if (mode.get() == keywordType.SIMPLE) {
            if (keyword.get().stream()
                .filter(k -> !k.isBlank())
                .map(String::toLowerCase)
                .noneMatch(message::contains)) return;
        } else {
            if (keywordRegexList.stream()
                .map(p -> p.matcher(message))
                .noneMatch(Matcher::find)) return;
        }

        if (messageToSend.get().isEmpty()) {
            error("There are no specified messages to send!");
            return;
        }

        String randomMessageToSend = messageToSend.get().get(new Random().nextInt(messageToSend.get().size())).trim();
        messagesQueue.add("/w " + name + " " + randomMessageToSend);
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (messageCooldown > 0) {
            messageCooldown--;
            return;
        }
        if (messagesQueue.isEmpty()) return;

        ChatUtils.sendPlayerMsg(Objects.requireNonNull(messagesQueue.poll()));
        messageCooldown = cooldown.get();
    }

    private void validateMessageToSend() {
        if (messageToSend.get().removeIf(String::isBlank)) error("Removing empty messages");
    }

    private void compileKeywordRegexList() {
        keywordRegexList.clear();

        for (int i = 0; i < keywordRegex.get().size(); ) {
            try {
                keywordRegexList.add(Pattern.compile(keywordRegex.get().get(i)));
                i++;
            } catch (PatternSyntaxException _) {
                String removed = keywordRegex.get().remove(i);
                error("Removing Invalid regex: %s", removed);
            }
        }
    }

    private enum keywordType {
        SIMPLE,
        REGEX
    }
}
