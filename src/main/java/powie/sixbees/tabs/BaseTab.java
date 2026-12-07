/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.tabs;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.WindowTabScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.gui.widgets.pressable.WConfirmedMinus;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import meteordevelopment.meteorclient.utils.world.Dimension;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.NotNull;
import powie.sixbees.utils.BaseUtils;
import powie.sixbees.utils.BaseUtils.Base;

import java.util.Comparator;
import java.util.Map;
import java.util.UUID;

import static meteordevelopment.meteorclient.MeteorClient.mc;
import static powie.sixbees.utils.Config.readBases;

public class BaseTab extends Tab {
    public BaseTab() {
        super("Bases");
    }

    @Override
    public TabScreen createScreen(GuiTheme theme) {
        return new BaseTabScreen(theme, this);
    }

    @Override
    public boolean isScreen(Screen screen) {
        return screen instanceof BaseTabScreen;
    }

    public static class BaseTabScreen extends WindowTabScreen {
        public Map<String, Base> bases;

        public BaseTabScreen(GuiTheme theme, Tab tab) {
            super(theme, tab);
            bases = readBases();
        }

        @Override
        public void initWidgets() {
            WTable table = add(theme.table()).expandX().minWidth(400).widget();
            initTable(table);

            add(theme.horizontalSeparator()).expandX();

            WButton addNew = add(theme.button("Add new base")).expandX().widget();
            addNew.action = () -> mc.gui.setScreen(new AddBaseScreen(this));
        }

        private void initTable(WTable table) {
            table.clear();

            if (bases.isEmpty()) {
                table.add(theme.label("No bases yet")).expandX().pad(10);
                return;
            }

            bases.entrySet().stream()
                .sorted(Comparator.comparing(v -> v.getValue().name()))
                .forEach(entry -> {
                    String BaseKey = entry.getKey();
                    Base baseValue = entry.getValue();

                    table.add(theme.label(baseValue.name()));

                    WButton edit = table.add(theme.button(GuiRenderer.EDIT)).expandCellX().right().widget();
                    edit.action = () -> mc.gui.setScreen(new AddBaseScreen(baseValue, BaseKey, this));

                    WConfirmedMinus delete = table.add(theme.confirmedMinus()).right().widget();
                    delete.action = () -> {
                        bases = BaseUtils.removeBase(BaseKey);
                        reload();
                    };

                    table.row();
                });
        }
    }

    // TODO: fix bug where pressing ESC doesn't return to parent window in some cases.
    public static class AddBaseScreen extends WindowScreen {
        private final AddBaseSettings settings = new AddBaseSettings();
        private final boolean isEdit;
        private final Base base;
        private final String baseId;
        private final BaseTabScreen parentWindow;

        /**
         * for adding new bases
         */
        public AddBaseScreen(BaseTabScreen parentWindow) {
            super(GuiThemes.get(), "New Base");
            isEdit = false;
            base = null;
            baseId = UUID.randomUUID().toString();
            this.parentWindow = parentWindow;
            parent = null; // This is so `.add-base` won't stay open when this screen closes
        }

        /**
         * for editing existing bases
         */
        public AddBaseScreen(@NotNull Base base, @NotNull String baseId, BaseTabScreen parentWindow) {
            super(GuiThemes.get(), "Edit \"" + base.name() + "\"");
            isEdit = true;
            this.base = base;
            this.baseId = baseId;
            this.parentWindow = parentWindow;
        }

        @Override
        public void initWidgets() {
            if (isEdit) {
                settings.name.set(base.name());
                settings.coords.set(base.coords());
                settings.radius.set(base.radius());
                settings.dimension.set(base.dimension());
            } else if (mc.player != null) {
                settings.coords.set(BlockPos.containing(mc.player.position()));
                settings.dimension.set(PlayerUtils.getDimension());
            }

            add(theme.settings(settings.settings)).expandX();

            // action buttons
            add(theme.horizontalSeparator()).expandX();
            WHorizontalList actionButtons = add(theme.horizontalList()).expandX().widget();
            WButton saveBtn = actionButtons.add(theme.button(isEdit ? "Update" : "Create")).expandX().widget();
            saveBtn.action = this::saveCoords;
            enterAction = this::saveCoords;

            WButton cancelBtn = actionButtons.add(theme.button("Cancel")).expandX().widget();
            cancelBtn.action = () -> mc.gui.setScreen(parentWindow);
        }

        private void saveCoords() {
            if (settings.name.get().trim().isBlank()) return;
            Map<String, Base> newBaseData = BaseUtils.saveBase(
                baseId,
                new Base(
                    settings.name.get().trim(),
                    settings.coords.get(),
                    settings.radius.get(),
                    settings.dimension.get()));
            if (parentWindow != null) {
                parentWindow.bases = newBaseData;
                parentWindow.reload();
            } else {
                ChatUtils.infoPrefix("Bases", settings.name.get().trim() + " saved.");
            }
            mc.gui.setScreen(parentWindow);
        }
    }

    private static class AddBaseSettings {
        public final Settings settings = new Settings();
        private final SettingGroup sgGeneral = settings.getDefaultGroup();

        private final Setting<String> name = sgGeneral.add(new StringSetting.Builder()
            .name("name")
            .description("The name of the location.")
            .placeholder("My secret base")
            .filter((text, _) -> (text.length() < 50))
            .build()
        );

        private final Setting<BlockPos> coords = sgGeneral.add(new BlockPosSetting.Builder()
            .name("coordinates")
            .description("The exact X, Y, Z coordinates of the location.") // Y-level doesn't matter
            .build()
        );

        private final Setting<Integer> radius = sgGeneral.add(new IntSetting.Builder()
            .name("radius")
            .description("The range around the coordinates. Anything within this area is considered part of the base.")
            .defaultValue(10000)
            .noSlider()
            .min(1)
            .build()
        );

        private final Setting<Dimension> dimension = sgGeneral.add(new EnumSetting.Builder<Dimension>()
            .name("dimension")
            .description("Which dimension the location is in.")
            .defaultValue(Dimension.Overworld)
            .build()
        );
    }
}
