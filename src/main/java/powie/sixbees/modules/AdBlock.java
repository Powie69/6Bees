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
import powie.sixbees.SixBees;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static powie.sixbees.utils.Checks.is6B6T;
import static powie.sixbees.utils.Checks.isDevEnvOrHasExtraArgs;

public class AdBlock extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> filterChat = sgGeneral.add(new BoolSetting.Builder()
        .name("server-announcements")
        .description("Blocks server announcements in chat")
        .defaultValue(true)
        .onChanged(_ -> isAllSettingsOff())
        .build()
    );

    private final Setting<Boolean> discordLinks = sgGeneral.add(new BoolSetting.Builder()
        .name("discord-links")
        .description("Blocks discord links sent by players")
        .defaultValue(true)
        .onChanged(_ -> isAllSettingsOff())
        .build()
    );

    private final Setting<Boolean> filterWithers = sgGeneral.add(new BoolSetting.Builder()
        .name("wither-bars")
        .description("Hides wither bars. Except for hotspots")
        .defaultValue(true)
        .onChanged(_ -> isAllSettingsOff())
        .build()
    );

    private Setting<Boolean> debugFilterChat;

    /**
     * @see <a href="https://regex101.com/r/QNPk9U/1">regex source</a>
     */
    private final Pattern discordLinkPattern = Pattern.compile("(https://)?(www\\.)?(((discord(app)?)?\\.com/invite)|((discord(app)?)?\\.gg))/");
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
        if (isAllSettingsOff()) toggle();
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
    private void onRenderBossBar(RenderBossBarEvent.BossIterator event) {
        if (!is6B6T()) return;
        if (!filterWithers.get()) return;

        List<LerpingBossEvent> filtered = new ArrayList<>();
        event.iterator.forEachRemaining(bar -> {
            if (bar.getName().getString().endsWith("- teleport with /hotspot")) filtered.add(bar);
        });
        event.iterator = filtered.iterator();
    }

    private boolean isAllSettingsOff() {
        if (!filterChat.get() && !discordLinks.get() && !filterWithers.get()) {
            error("No settings are enabled!");
            return true;
        }
        return false;
    }
}
