/*
 * Copyright (C) 2026 Powie69
 * This file is part of 6Bees.
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Please provide attribution when using or redistributing this code.
 * Derivative works must remain under the same license.
 */

package powie.sixbees.modules;

import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.renderer.Renderer2D;
import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.NametagUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.meteorclient.utils.world.Dimension;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.joml.Vector3d;
import powie.sixbees.SixBees;
import powie.sixbees.utils.BaseUtils;

import java.util.List;

import static meteordevelopment.meteorclient.utils.player.PlayerUtils.distanceToCamera;
import static meteordevelopment.meteorclient.utils.player.PlayerUtils.getDimension;


/**
 * Waypoints locations are derived from <a href="https://map.argus.tools/data/xmas-trees.json">Argus community map</a>
 * <p>
 * If you're a maintainer of Argus and you don't like this, please contact me on discord (powie_uwu) instead of screwing me over instantly
 */
public class TreeWaypoints extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgColor = settings.createGroup("Color");

    private final Setting<Boolean> textWhenLooking = sgGeneral.add(new BoolSetting.Builder()
        .name("text-when-looking")
        .description("Only render the tree name and distance when the marker is near the center of the screen.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> textRenderDistance = sgGeneral.add(new IntSetting.Builder()
        .name("text-render-distance")
        .description("Maximum distance from the center of the screen at which text will be rendered.")
        .defaultValue(100)
        .min(0)
        .sliderMax(200)
        .visible(textWhenLooking::get)
        .build()
    );

    private final Setting<Integer> renderDistance = sgGeneral.add(new IntSetting.Builder()
        .name("max-visible-distance")
        .description("Maximum distance in blocks at which tree waypoints are rendered.")
        .defaultValue(30_000)
        .min(1)
        .noSlider()
        .build()
    );

    private final Setting<SettingColor> textColor = sgColor.add(new ColorSetting.Builder()
        .name("text-color")
        .description("The color of the tree label.")
        .defaultValue(new SettingColor(255, 255, 255))
        .build()
    );

    // default color from https://www.figma.com/colors/forest-green/
    private final Setting<SettingColor> iconColor = sgColor.add(new ColorSetting.Builder()
        .name("icon-color")
        .description("The color tint of the tree icon.")
        .defaultValue(new SettingColor(46, 111, 64))
        .build()
    );

    private static final Identifier TREE_ICON = Identifier.fromNamespaceAndPath("sixbees", "tree.png");

    private static final List<Tree> TREES_DATA = List.of(
        new Tree(1, new BlockPos(5075, 89, 5402)),
        new Tree(2, new BlockPos(6808, 70, -3016)),
        new Tree(3, new BlockPos(8988, 105, -1855)),
        new Tree(4, new BlockPos(7191, 75, -6793)),
        new Tree(5, new BlockPos(-5833, 80, 2711)),
        new Tree(6, new BlockPos(-5656, 103, -1160)),
        new Tree(7, new BlockPos(2144, 110, -6176)),
        new Tree(8, new BlockPos(-1993, 87, 6007)),
        new Tree(9, new BlockPos(-1543, 130, -6239)),
        new Tree(10, new BlockPos(-5632, 128, 2936)),
        new Tree(11, new BlockPos(-5488, 87, -3136)),
        new Tree(12, new BlockPos(-3383, 62, 5350)),
        new Tree(13, new BlockPos(5335, 163, 3367)),
        new Tree(14, new BlockPos(6040, 135, 1384)),
        new Tree(15, new BlockPos(5751, 113, -2187)),
        new Tree(16, new BlockPos(6448, 97, -720)),
        new Tree(17, new BlockPos(-4800, 87, -3888)),
        new Tree(18, new BlockPos(-848, 102, 3936)),
        new Tree(19, new BlockPos(7868, 85, 3517)),
        new Tree(20, new BlockPos(2899, 75, 1077), Dimension.Nether),
        new Tree(21, new BlockPos(-7643, 63, -5033)),
        new Tree(22, new BlockPos(8098, 63, -5247)),
        new Tree(23, new BlockPos(2484, 80, -2891), Dimension.End),
        new Tree(24, new BlockPos(-4189, 63, 7832))
    );

    public TreeWaypoints() {
        super(SixBees.CATEGORY, "tree-waypoints", "Shows waypoints for all known Christmas tree locations.");
    }

    @EventHandler
    private void onRender2D(Render2DEvent event) {
        TextRenderer text = TextRenderer.get();
        Vector3d center = new Vector3d(mc.getWindow().getWidth() / 2.0, mc.getWindow().getHeight() / 2.0, 0);
        int textRenderDist = textRenderDistance.get();
        Dimension playerDim = getDimension();
        AbstractTexture icon = mc.getTextureManager().getTexture(TREE_ICON);

        for (Tree tree : TREES_DATA) {
            // temporary module anyway so idc about "it lives in the wrong package"
            // also I plan to hardcode the values soon hence why I'm doing this
            BlockPos p = BaseUtils.convertCoords(tree.pos(), tree.dimension(), playerDim);
            if (p == null) continue;

            Vector3d pos = new Vector3d(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5);
            double dist = distanceToCamera(pos.x, pos.y, pos.z);
            if (dist > renderDistance.get()) continue;
            if (!NametagUtils.to2D(pos, 1.4)) continue;

            NametagUtils.begin(pos, event.graphics);
            Renderer2D.TEXTURE.begin();
            Renderer2D.TEXTURE.texQuad(-16, -16, 32, 32, iconColor.get());
            Renderer2D.TEXTURE.render(icon.getTextureView(), icon.getSampler());
            if (!textWhenLooking.get() || pos.distance(center) <= textRenderDist) {
                text.begin(event.graphics);

                String label = "Tree " + tree.number();
                text.render(label, -text.getWidth(label) / 2, -16 - text.getHeight(), textColor.get(), true);

                String distText = String.format("%d blocks", (int) Math.round(dist));
                text.render(distText, -text.getWidth(distText) / 2, 16, textColor.get(), true);

                text.end();
            }
            NametagUtils.end(event.graphics);
        }
    }

    public record Tree(int number, BlockPos pos, Dimension dimension) {
        public Tree {
            // Gson passes null for files saved before this field existed
            if (dimension == null) dimension = Dimension.Overworld;
        }

        public Tree(int number, BlockPos pos) {
            this(number, pos, Dimension.Overworld);
        }
    }
}
