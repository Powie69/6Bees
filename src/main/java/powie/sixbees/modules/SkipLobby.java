/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import meteordevelopment.meteorclient.events.entity.EntityAddedEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.world.Timer;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import powie.sixbees.SixBees;
import powie.sixbees.mixin.TextDisplayAccessor;

import java.util.ArrayList;
import java.util.List;

import static powie.sixbees.utils.Checks.isDevEnvOrHasExtraArgs;

public class SkipLobby extends Module {
    private Setting<Integer> multiplier;

    private final List<Display.TextDisplay> potentialDisplayText = new ArrayList<>();
    private Display.TextDisplay target;

    public SkipLobby() {
        super(SixBees.CATEGORY, "skip-lobby", "Skips Lobby server and goes straight to main server");
        if (isDevEnvOrHasExtraArgs()) {
            SettingGroup sgGeneral = settings.getDefaultGroup();
            multiplier = sgGeneral.add(new IntSetting.Builder()
                .name("multiplier")
                .defaultValue(1)
                .build()
            );
        }
    }

    @Override
    public void onDeactivate() {
        reset();
        potentialDisplayText.clear();
    }

    @EventHandler
    private void onEntityAdded(EntityAddedEvent event) {
        if (event.entity instanceof Display.TextDisplay textDisplay) potentialDisplayText.add(textDisplay);
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (target != null) {
            mc.options.keyUp.setDown(true);
            return;
        }

        potentialDisplayText.removeIf(textDisplay -> {
            Component text = textDisplay.getEntityData().get(TextDisplayAccessor.dataTextId());
            if (text.getString().equalsIgnoreCase("\nWalk into the portal\nto play 6b6t\n")) {
                target = textDisplay;
                Modules.get().get(Timer.class).setOverride(isDevEnvOrHasExtraArgs() ? multiplier.get() : 10);
                // yes this is all that there is to it
            }
            return true;
        });
    }

    private void reset() {
        Modules.get().get(Timer.class).setOverride(Timer.OFF);
        mc.options.keyUp.setDown(false);
        target = null;
    }
}
