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
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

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
        event.setDisplay(cleanPlayerPrefix(event));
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

    /**
     * Components are immutable styled trees, so the prefix can't be edited as a plain string
     * without dropping formatting. This mirrors Meteor's BetterChat anti-spam/anti-clear code:
     * visit the styled text chunks and rebuild a {@link MutableComponent} with each style intact.
     * Only text before the {@code »} is cleaned; the arrow and message are copied through unchanged.
     */
    private Component cleanPlayerPrefix(PlayerMsgReceivedEvent event) {
        int arrow = event.getRawMessage().indexOf('»');
        List<Component> prefix = new ArrayList<>();
        MutableComponent suffix = Component.empty();
        int[] offset = {0};

        event.getDisplay().visit((style, text) -> {
            int start = offset[0];
            int end = start + text.length();
            offset[0] = end;

            String prefixText = start < arrow ? text.substring(0, Math.min(text.length(), arrow - start)) : "";
            String suffixText = end <= arrow ? "" : start >= arrow ? text : text.substring(arrow - start);

            if (!prefixText.isEmpty()) prefix.add(Component.literal(prefixText).withStyle(style));
            if (!suffixText.isEmpty()) suffix.append(Component.literal(suffixText).withStyle(style));
            return Optional.empty();
        }, Style.EMPTY);

        return cleanPrefix(prefix).append(suffix);
    }

    private MutableComponent cleanPrefix(List<Component> pieces) {
        StringBuilder joined = new StringBuilder();
        for (Component piece : pieces) joined.append(piece.getString().replaceAll("\\s", " "));

        String cleaned = EMOJI_PATTERN.matcher(joined)
            .replaceAll("")
            .replaceAll("\\s+", " ")
            .replaceAll("\\[\\s+", "[")
            .replaceAll("\\s+]", "]")
            .stripLeading();

        // cleaned is a subsequence of joined — mark surviving chars, regroup by piece
        boolean[] keep = new boolean[joined.length()];
        for (int i = 0, c = 0; i < joined.length() && c < cleaned.length(); i++) {
            if (joined.charAt(i) == cleaned.charAt(c)) {
                keep[i] = true;
                c++;
            }
        }

        MutableComponent out = Component.empty();
        int pos = 0;
        for (Component piece : pieces) {
            StringBuilder sb = new StringBuilder();
            for (int i = pos; i < pos + piece.getString().length(); i++) {
                if (keep[i]) sb.append(joined.charAt(i));
            }
            if (!sb.isEmpty()) out.append(Component.literal(sb.toString()).withStyle(piece.getStyle()));
            pos += piece.getString().length();
        }
        return out;
    }
}
