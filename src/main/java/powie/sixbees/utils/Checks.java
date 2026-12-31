/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.utils;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ServerData;

import java.util.Set;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class Checks {
    /**
     * <a href="https://github.com/6b6t/AnarchyMod/blob/main/src/main/java/net/blockhost/anarchymod/Domains.java">Source (unavailable as of Dec 31, 2026)</a>
     * <a href="https://www.6b6t.org/api/anarchy-mod.json">Other source</a>
     */
    private static final Set<String> DOMAINS = Set.of("6b6t.org", "10b10t.org", "6b6t.cc", "6b6t.me", "7b7t.me", "8b8t.org", "8b8t.xyz", "alacity.net", "anarchypvp.pw", "l2x9.org", "simpleanarchy.org");
    private static final boolean EXTRA_FEATURES_ENABLED = FabricLoader.getInstance().isDevelopmentEnvironment()
        || Boolean.getBoolean("sixbees.extra") // -Dsixbees.extra=true
        || GlobalSettings.extraFeatures.get();

    public static boolean is6B6T() {
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) return true; // Bypass check in dev environment
        ServerData server = mc.getCurrentServer();
        if (server == null || server.isLan()) return false;
        String ip = server.ip.split(":")[0].toLowerCase();
        return DOMAINS.stream().anyMatch(d -> ip.equals(d) || ip.endsWith("." + d));
    }

    public static boolean isDevEnvOrHasExtraArgs() {
//        return false;
        return EXTRA_FEATURES_ENABLED;
    }
}
