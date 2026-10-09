package com.fixbyte.screensaver;

import java.util.prefs.Preferences;

public final class ScreensaverSettingsStore {

    private static final String KEY_SPEED = "logoSpeedPxPerFrame";
    private static final String KEY_MOUSE_THRESHOLD = "mouseExitThresholdPx";
    private static final String KEY_SHOW_HINT = "showExitHint";
    private static final String KEY_BACKGROUND_MODE = "backgroundMode";
    private static final String KEY_BACKGROUND_COLOR = "backgroundColorRgb";
    private static final String KEY_CUSTOM_LOGO = "customLogo";

    private static final Preferences PREFS = Preferences.userRoot().node("fixbyte/screensaver");

    private ScreensaverSettingsStore() {
    }

    public static ScreensaverSettings load() {
        ScreensaverSettings defaults = ScreensaverSettings.defaults();
        return new ScreensaverSettings(
                PREFS.getInt(KEY_SPEED, defaults.logoSpeedPxPerFrame()),
                PREFS.getInt(KEY_MOUSE_THRESHOLD, defaults.mouseExitThresholdPx()),
                PREFS.getBoolean(KEY_SHOW_HINT, defaults.showExitHint()),
                parseBackgroundMode(PREFS.get(KEY_BACKGROUND_MODE, defaults.backgroundMode().name())),
                PREFS.getInt(KEY_BACKGROUND_COLOR, defaults.backgroundColorRgb()),
                PREFS.getBoolean(KEY_CUSTOM_LOGO, defaults.customLogo())
        ).normalized();
    }

    public static void save(ScreensaverSettings settings) {
        ScreensaverSettings normalized = settings.normalized();
        PREFS.putInt(KEY_SPEED, normalized.logoSpeedPxPerFrame());
        PREFS.putInt(KEY_MOUSE_THRESHOLD, normalized.mouseExitThresholdPx());
        PREFS.putBoolean(KEY_SHOW_HINT, normalized.showExitHint());
        PREFS.put(KEY_BACKGROUND_MODE, normalized.backgroundMode().name());
        PREFS.putInt(KEY_BACKGROUND_COLOR, normalized.backgroundColorRgb());
        PREFS.putBoolean(KEY_CUSTOM_LOGO, normalized.customLogo());
    }

    static ScreensaverSettings.BackgroundMode parseBackgroundMode(String value) {
        try {
            return ScreensaverSettings.BackgroundMode.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException ex) {
            return ScreensaverSettings.BackgroundMode.COLOR;
        }
    }
}
