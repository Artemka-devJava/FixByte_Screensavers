public record ScreensaverSettings(
        int logoSpeedPxPerFrame,
        int mouseExitThresholdPx,
        boolean showExitHint
) {
    public static final int MIN_SPEED = 1;
    public static final int MAX_SPEED = 12;
    public static final int MIN_MOUSE_THRESHOLD = 1;
    public static final int MAX_MOUSE_THRESHOLD = 40;

    public static ScreensaverSettings defaults() {
        return new ScreensaverSettings(2, 4, true);
    }

    public ScreensaverSettings normalized() {
        return new ScreensaverSettings(
                clamp(logoSpeedPxPerFrame, MIN_SPEED, MAX_SPEED),
                clamp(mouseExitThresholdPx, MIN_MOUSE_THRESHOLD, MAX_MOUSE_THRESHOLD),
                showExitHint
        );
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

