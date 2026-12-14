/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import powie.sixbees.utils.stats.FetchStats;
import powie.sixbees.utils.stats.PlayerStats.Stats;
import powie.sixbees.utils.stats.PlayerStats.Stats.Period;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class FetchStatsIT {
    private static final String USERNAME = "Powie69";

    @Test
    void fetchesAndParsesStats() {
        Stats stats = FetchStats.getStats(USERNAME);

        assertTrue(USERNAME.equalsIgnoreCase(stats.name()));
        assertNotNull(stats.memberSince());
        assertTrue(stats.memberSince().isBefore(LocalDate.now()));

        assertNonNegative(stats.last7Days());
        assertNonNegative(stats.last30Days());
        assertNonNegative(stats.allTime());

        assertAtLeast(stats.last30Days(), stats.last7Days());
        assertAtLeast(stats.allTime(), stats.last30Days());
    }

    private static void assertNonNegative(Period p) {
        assertNotNull(p);
        assertFalse(p.playtime().isNegative());
        assertTrue(p.blocksWalkedKm() >= 0);
        assertTrue(p.blocksFlownKm() >= 0);
        assertTrue(p.kills() >= 0);
        assertTrue(p.deaths() >= 0);
        assertTrue(p.jumps() >= 0);
        assertTrue(p.mobKills() >= 0);
        assertTrue(p.netherrackMined() >= 0);
        assertTrue(p.tntPlaced() >= 0);
        assertTrue(p.endCrystalsPlaced() >= 0);
        assertTrue(p.totemsUsed() >= 0);
        assertTrue(p.cakeSlicesEaten() >= 0);
        assertTrue(p.goldenHoesCrafted() >= 0);
        assertTrue(p.enchantedGoldenApplesEaten() >= 0);
        assertTrue(p.cigarsSmoked() >= 0);
        assertTrue(p.carpetsPlaced() >= 0);
    }

    private static void assertAtLeast(Period larger, Period smaller) {
        assertTrue(larger.playtime().compareTo(smaller.playtime()) >= 0);
        assertTrue(larger.blocksWalkedKm() >= smaller.blocksWalkedKm());
        assertTrue(larger.blocksFlownKm() >= smaller.blocksFlownKm());
        assertTrue(larger.kills() >= smaller.kills());
        assertTrue(larger.deaths() >= smaller.deaths());
        assertTrue(larger.jumps() >= smaller.jumps());
        assertTrue(larger.mobKills() >= smaller.mobKills());
        assertTrue(larger.netherrackMined() >= smaller.netherrackMined());
        assertTrue(larger.tntPlaced() >= smaller.tntPlaced());
        assertTrue(larger.endCrystalsPlaced() >= smaller.endCrystalsPlaced());
        assertTrue(larger.totemsUsed() >= smaller.totemsUsed());
        assertTrue(larger.cakeSlicesEaten() >= smaller.cakeSlicesEaten());
        assertTrue(larger.goldenHoesCrafted() >= smaller.goldenHoesCrafted());
        assertTrue(larger.enchantedGoldenApplesEaten() >= smaller.enchantedGoldenApplesEaten());
        assertTrue(larger.cigarsSmoked() >= smaller.cigarsSmoked());
        assertTrue(larger.carpetsPlaced() >= smaller.carpetsPlaced());
    }
}
