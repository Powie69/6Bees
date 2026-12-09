package powie.sixbees.themes;

import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

public class SixBeesTheme extends MeteorGuiTheme implements RecolorGuiTheme {
    @Override
    public String getName() {
        return "6Bees";
    }

    @Override
    public SettingColor getAccentColor() {
        return new SettingColor(255, 206, 43);
    }
}
