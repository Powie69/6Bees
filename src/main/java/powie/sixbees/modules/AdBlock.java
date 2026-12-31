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
import meteordevelopment.meteorclient.events.render.RenderBossBarEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import powie.sixbees.SixBees;
import powie.sixbees.events.PlayerMsgReceivedEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static powie.sixbees.utils.Checks.is6B6T;
import static powie.sixbees.utils.Checks.isDevEnvOrHasExtraArgs;

public class AdBlock extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> filterChat = sgGeneral.add(new BoolSetting.Builder()
        .name("server-announcements")
        .description("Blocks server announcements in chat")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> cleanPlayerMsg = sgGeneral.add(new BoolSetting.Builder()
        .name("clean-player-messages")
        .description("removes emojis from player's username")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> discordLinks = sgGeneral.add(new BoolSetting.Builder()
        .name("discord-links")
        .description("Blocks discord links sent by players")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> filterWithers = sgGeneral.add(new BoolSetting.Builder()
        .name("wither-bars")
        .description("Hides wither bars. Except for hotspots")
        .defaultValue(true)
        .build()
    );

    private Setting<Boolean> debugFilterChat;

    /**
     * @see <a href="https://regex101.com/r/QNPk9U/1">regex source</a>
     */
    private final Pattern discordLinkPattern = Pattern.compile("(https://)?(www\\.)?(((discord(app)?)?\\.com/invite)|((discord(app)?)?\\.gg))/");
    private final Pattern EMOJI_PATTERN = Pattern.compile("[\\p{So}\\p{Sk}\\p{Cs}\\uFE0F\\u200D\\u20E3]|[\\uD83C-\\uD83E][\\uDC00-\\uDFFF]");
    private final List<Pattern> messagePatterns = List.of(
        Pattern.compile("Please add your email "),
        Pattern.compile("▬▬▬▬▬▬▬▬▬▬ 6b6t »"),
        Pattern.compile("▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬ 6b6t »"),
        Pattern.compile("6b6t » [\\s\\S]*\\\\n\\u25AC{3,}$"),
        Pattern.compile("Waiting \\d+s\\? Legend cuts /tpa warmup to \\d+s"),
        Pattern.compile("Fast \\d+s teleport via .+?'s Legend perk\\. Keep \\d+s on every teleport")
    );

    // TODO: use 6bees-data for rules
    // TODO: setting for blocking GitHub links maybe
    // TODO: custom widget for showing blocked stats
    public AdBlock() {
        super(SixBees.CATEGORY, "ad-block", "Blocks ads in various mediums");
        if (isDevEnvOrHasExtraArgs()) {
            debugFilterChat = sgGeneral.add(new BoolSetting.Builder()
                .name("debug-filter-chat")
                .description("shows blocked server messages")
                .defaultValue(false)
                .build()
            );
        }
    }

    @Override
    public void onActivate() {
        if (!is6B6T()) error("This module is only compatible with 6b6t");
    }

    @EventHandler
    private void onMessageReceive(ReceiveMessageEvent event) {
        if (!is6B6T()) return;
        String message = event.getMessage().getString();

        if (filterChat.get()) {
            for (Pattern rule : messagePatterns) {
                if (!rule.matcher(message).lookingAt()) continue;
                event.cancel();

                if (!isDevEnvOrHasExtraArgs() || !debugFilterChat.get()) return;
                MutableComponent infoText = Component.literal(
                    "Blocked server message rule #" + (messagePatterns.indexOf(rule) + 1)
                ).withStyle(style -> style.withHoverEvent(
                    new HoverEvent.ShowText(Component.literal(message))
                ));
                info(infoText);
                return;
            }
        }

        if (discordLinks.get() && discordLinkPattern.matcher(message).find()) event.cancel();
    }

    @EventHandler
    private void onPlayerMsgReceived(PlayerMsgReceivedEvent event) {
        if (!is6B6T() || !cleanPlayerMsg.get()) return;
        event.setDisplay(stripEmojiFromPrefix(event));
    }

    @EventHandler
    private void onRenderBossBar(RenderBossBarEvent.BossIterator event) {
        if (!is6B6T()) return;
        if (!filterWithers.get()) return;

        List<LerpingBossEvent> filtered = new ArrayList<>();
        event.iterator.forEachRemaining(bar -> {
            if (bar.getName().getString().endsWith("- teleport with /hotspot")) filtered.add(bar);
        });
        event.iterator = filtered.iterator();
    }

    private Component stripEmojiFromPrefix(PlayerMsgReceivedEvent event) {
        int arrow = event.getRawMessage().indexOf('»');
        List<Component> prefix = new ArrayList<>();
        MutableComponent suffix = Component.empty();
        int[] offset = {0};

        event.getDisplay().visit((style, text) -> {
            int split = Math.clamp(arrow - offset[0], 0, text.length());
            offset[0] += text.length();

            if (split > 0) prefix.add(Component.literal(text.substring(0, split)).withStyle(style));
            if (split < text.length()) suffix.append(Component.literal(text.substring(split)).withStyle(style));
            return Optional.empty();
        }, Style.EMPTY);

        return stripEmoji(prefix).append(suffix);
    }

    private MutableComponent stripEmoji(List<Component> pieces) {
        String joined = pieces.stream()
            .map(Component::getString)
            .collect(Collectors.joining())
            .replaceAll("\\s", " ");

        String cleaned = EMOJI_PATTERN.matcher(joined)
            .replaceAll("")
            .replaceAll("\\s+", " ")
            .replaceAll("\\[\\s+", "[")
            .replaceAll("\\s+]", "]")
            .stripLeading();

        // `cleaned` is flat and lost each piece's style, so find which `joined` chars survived
        boolean[] keep = survivingIndexes(joined, cleaned);

        MutableComponent out = Component.empty();
        int pos = 0;
        for (Component piece : pieces) {
            int end = pos + piece.getString().length();
            StringBuilder kept = new StringBuilder();
            for (; pos < end; pos++) {
                if (keep[pos]) kept.append(joined.charAt(pos));
            }
            if (!kept.isEmpty()) out.append(Component.literal(kept.toString()).withStyle(piece.getStyle()));
        }
        return out;
    }

    private static boolean[] survivingIndexes(String before, String after) {
        boolean[] survived = new boolean[before.length()];
        int next = 0;
        for (int i = 0; i < before.length() && next < after.length(); i++) {
            if (before.charAt(i) == after.charAt(next)) {
                survived[i] = true;
                next++;
            }
        }
        // not a subsequence: keep the original rather than mangle it
        if (next < after.length()) Arrays.fill(survived, true);
        return survived;
    }
}
