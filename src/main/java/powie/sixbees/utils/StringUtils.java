/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.utils;

public class StringUtils {
    public static String toPossessive(String input) {
        String trimmed = input.trim();
        if (trimmed.isEmpty()) return "";
        boolean endsWithS = trimmed.substring(trimmed.length() - 1).equalsIgnoreCase("s");
        return endsWithS ? trimmed + "'" : trimmed + "'s";
    }

    public static String formatNumber(int number) {
        return String.format("%,d", number);
    }
}
