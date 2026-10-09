package com.fixbyte.screensaver;

public record ScreensaverSettings(
        int logoSpeedPxPerFrame,
        int mouseExitThresholdPx,
        boolean showExitHint,
        BackgroundMode backgroundMode,
        int backgroundColorRgb,
        boolean customLogo
) {
    public static final int MIN_SPEED = 1;
    public static final int MAX_SPEED = 12;
    public static final int MIN_MOUSE_THRESHOLD = 1;
    public static final int MAX_MOUSE_THRESHOLD = 40;
    public static final int DEFAULT_BACKGROUND_RGB = 0x000000;

    public enum BackgroundMode {
        COLOR,
        IMAGE
    }

    public static ScreensaverSettings defaults() {
        return new ScreensaverSettings(2, 4, true, BackgroundMode.COLOR, DEFAULT_BACKGROUND_RGB, false);
    }

    public ScreensaverSettings normalized() {
        return new ScreensaverSettings(
                clamp(logoSpeedPxPerFrame, MIN_SPEED, MAX_SPEED),
                clamp(mouseExitThresholdPx, MIN_MOUSE_THRESHOLD, MAX_MOUSE_THRESHOLD),
                showExitHint,
                backgroundMode == null ? BackgroundMode.COLOR : backgroundMode,
                backgroundColorRgb & 0xFFFFFF,
                customLogo
        );
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
