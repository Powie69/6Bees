/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.Utils;
import net.minecraft.commands.suggestions.SuggestionContext;
import powie.sixbees.gui.BaseTab.AddBaseScreen;

public class AddBase extends Command {
    public AddBase() {
        super("add-base", "opens the add base gui");
    }

    @Override
    public void build(LiteralArgumentBuilder<SuggestionContext> builder) {
        builder.executes(_ -> {
            Utils.screenToOpen = new AddBaseScreen(null);
            return SINGLE_SUCCESS;
        });
    }
}
