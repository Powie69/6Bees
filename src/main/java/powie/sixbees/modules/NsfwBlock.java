/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import com.mojang.blaze3d.Blaze3D;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.resources.Identifier;
import powie.sixbees.SixBees;

import java.net.URI;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static powie.sixbees.utils.Checks.isDevEnvOrHasExtraArgs;
import static powie.sixbees.utils.Config.readMaps;

public class NsfwBlock extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> replace = sgGeneral.add(new BoolSetting.Builder()
        .name("replace-with-6bees-logo")
        .description("Replaces the NSFW map art with 6bees logo")
        .defaultValue(true)
        .build()
    );

    private Setting<Boolean> debugInfo;

    private final Identifier TRANSPARENT_TEXTURE = Identifier.fromNamespaceAndPath("sixbees", "transparent.png");
    private final Identifier ICON_TEXTURE = Identifier.fromNamespaceAndPath("sixbees", "icon.png");

    public NsfwBlock() {
        super(SixBees.CATEGORY, "nsfw-blocker", "Blocks rendering of NSFW map arts");

        if (!isDevEnvOrHasExtraArgs()) return; // lol
        debugInfo = sgGeneral.add(new BoolSetting.Builder()
            .name("debug-info")
            .description("Enables debug info")
            .build()
        );
    }

    public static final AtomicReference<Set<Integer>> NSFW_MAPS = new AtomicReference<>(readMaps());

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList l = theme.verticalList();

        l.add(theme.label("To block your own maps, check out powhax"));
        WButton powhaxButton = l.add(theme.button("View powhax on GitHub")).widget();
        powhaxButton.action = () -> Blaze3D.openUri(URI.create("https://github.com/Powie69/powhax"));

        l.add(theme.horizontalSeparator()).expandX();

        l.add(theme.label("If a NSFW map ins't blocked,\nplease consider contributing to the data set <3"));
        WButton sixBeesDataButton = l.add(theme.button("View 6bees-data on GitHub")).widget();
        sixBeesDataButton.action = () -> Blaze3D.openUri(URI.create("https://github.com/Powie69/6bees-data"));
        return l;
    }

    @Override
    public void onActivate() {
        if (isDevEnvOrHasExtraArgs() && debugInfo.get()) info(NSFW_MAPS.toString());
    }

    public Identifier getMapTexture() {
        return replace.get() ? ICON_TEXTURE : TRANSPARENT_TEXTURE;
    }
}
