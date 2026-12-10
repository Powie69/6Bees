/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.utils;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.config.Config;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

public class GlobalSettings {
    /**
     * ConfigMixin registers these during Config construction. Settings added in
     * {@link MeteorAddon#onInitialize()} miss Meteor's first config load and never
     * see saved values.
     */
    private static final List<Setting<?>> SETTINGS = new ArrayList<>();

    public static final Setting<Boolean> extraFeatures = track(new BoolSetting.Builder()
        .name("extra-features")
        .description(getExtraFeaturesDescription())
        .defaultValue(false)
        .build()
    );

    // helpers
    private static String getExtraFeaturesDescription() {
        String extraFeaturesDescription = "Whether to add extra features. restart required";
        if (Boolean.getBoolean("sixbees.extra"))
            extraFeaturesDescription += "\nThis setting is overridden by JVM arguments.";
        if (FabricLoader.getInstance().isDevelopmentEnvironment())
            extraFeaturesDescription += "\nThis setting is overridden in development environments.";
        return extraFeaturesDescription;
    }

    // registration
    private static <T> Setting<T> track(Setting<T> setting) {
        SETTINGS.add(setting);
        return setting;
    }

    public static void registerInto(Config config) {
        SettingGroup group = config.settings.createGroup("6bees");
        SETTINGS.forEach(group::add);
    }
}
