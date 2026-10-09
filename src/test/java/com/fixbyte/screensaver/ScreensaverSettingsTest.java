package com.fixbyte.screensaver;

import org.junit.jupiter.api.Test;

import static com.fixbyte.screensaver.ScreensaverSettings.BackgroundMode;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScreensaverSettingsTest {

    @Test
    void normalizedClampsOutOfRangeValues() {
        ScreensaverSettings normalized = new ScreensaverSettings(100, -5, false, null, 0xFF123456, true).normalized();
        assertEquals(ScreensaverSettings.MAX_SPEED, normalized.logoSpeedPxPerFrame());
        assertEquals(ScreensaverSettings.MIN_MOUSE_THRESHOLD, normalized.mouseExitThresholdPx());
        assertFalse(normalized.showExitHint());
        assertEquals(BackgroundMode.COLOR, normalized.backgroundMode());
        assertEquals(0x123456, normalized.backgroundColorRgb(), "альфа-канал должен отбрасываться");
        assertTrue(normalized.customLogo());
    }

    @Test
    void normalizedKeepsValidValues() {
        ScreensaverSettings settings = new ScreensaverSettings(5, 10, true, BackgroundMode.IMAGE, 0x336699, false);
        assertEquals(settings, settings.normalized());
    }

    @Test
    void defaultsAreAlreadyNormalized() {
        ScreensaverSettings defaults = ScreensaverSettings.defaults();
        assertEquals(defaults, defaults.normalized());
        assertEquals(BackgroundMode.COLOR, defaults.backgroundMode());
        assertEquals(ScreensaverSettings.DEFAULT_BACKGROUND_RGB, defaults.backgroundColorRgb());
        assertFalse(defaults.customLogo());
    }

    @Test
    void unknownStoredBackgroundModeFallsBackToColor() {
        assertEquals(BackgroundMode.IMAGE, ScreensaverSettingsStore.parseBackgroundMode("IMAGE"));
        assertEquals(BackgroundMode.COLOR, ScreensaverSettingsStore.parseBackgroundMode("VIDEO"));
        assertEquals(BackgroundMode.COLOR, ScreensaverSettingsStore.parseBackgroundMode(null));
    }
}
