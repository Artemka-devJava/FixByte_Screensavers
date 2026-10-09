package com.fixbyte.screensaver;

import java.util.Random;

/**
 * Движение логотипа с отскоком от краёв. Не зависит от Swing, чтобы логику можно было тестировать.
 */
final class LogoMotion {

    private static final double MIN_ANGLE = Math.toRadians(30);
    private static final double MAX_ANGLE = Math.toRadians(60);

    private final Random random;
    private double x;
    private double y;
    private double dirX;
    private double dirY;
    private boolean placed;

    LogoMotion(Random random) {
        this.random = random;
        double angle = MIN_ANGLE + random.nextDouble() * (MAX_ANGLE - MIN_ANGLE);
        dirX = Math.cos(angle) * (random.nextBoolean() ? 1 : -1);
        dirY = Math.sin(angle) * (random.nextBoolean() ? 1 : -1);
    }

    /**
     * Сдвигает логотип на {@code speedPxPerSec * dtSec}. Первый вызов ставит логотип
     * в случайную точку области.
     */
    void step(double dtSec, double speedPxPerSec,
              double areaWidth, double areaHeight, double logoWidth, double logoHeight) {
        double maxX = Math.max(0, areaWidth - logoWidth);
        double maxY = Math.max(0, areaHeight - logoHeight);

        if (!placed) {
            x = random.nextDouble() * maxX;
            y = random.nextDouble() * maxY;
            placed = true;
            return;
        }

        double distance = speedPxPerSec * dtSec;
        x += dirX * distance;
        y += dirY * distance;

        if (x < 0) {
            x = -x;
            dirX = Math.abs(dirX);
        } else if (x > maxX) {
            x = 2 * maxX - x;
            dirX = -Math.abs(dirX);
        }
        if (y < 0) {
            y = -y;
            dirY = Math.abs(dirY);
        } else if (y > maxY) {
            y = 2 * maxY - y;
            dirY = -Math.abs(dirY);
        }

        // Страхует от вылета, если область резко уменьшилась (например, ресайз превью).
        x = clamp(x, maxX);
        y = clamp(y, maxY);
    }

    boolean isPlaced() {
        return placed;
    }

    double x() {
        return x;
    }

    double y() {
        return y;
    }

    double dirX() {
        return dirX;
    }

    double dirY() {
        return dirY;
    }

    private static double clamp(double value, double max) {
        return Math.max(0, Math.min(max, value));
    }
}
