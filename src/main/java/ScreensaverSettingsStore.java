import java.util.prefs.Preferences;

public final class ScreensaverSettingsStore {

    private static final String KEY_SPEED = "logoSpeedPxPerFrame";
    private static final String KEY_MOUSE_THRESHOLD = "mouseExitThresholdPx";
    private static final String KEY_SHOW_HINT = "showExitHint";

    private static final Preferences PREFS = Preferences.userRoot().node("fixbyte/screensaver");

    private ScreensaverSettingsStore() {
    }

    public static ScreensaverSettings load() {
        ScreensaverSettings defaults = ScreensaverSettings.defaults();
        return new ScreensaverSettings(
                PREFS.getInt(KEY_SPEED, defaults.logoSpeedPxPerFrame()),
                PREFS.getInt(KEY_MOUSE_THRESHOLD, defaults.mouseExitThresholdPx()),
                PREFS.getBoolean(KEY_SHOW_HINT, defaults.showExitHint())
        ).normalized();
    }

    public static void save(ScreensaverSettings settings) {
        ScreensaverSettings normalized = settings.normalized();
        PREFS.putInt(KEY_SPEED, normalized.logoSpeedPxPerFrame());
        PREFS.putInt(KEY_MOUSE_THRESHOLD, normalized.mouseExitThresholdPx());
        PREFS.putBoolean(KEY_SHOW_HINT, normalized.showExitHint());
    }
}

