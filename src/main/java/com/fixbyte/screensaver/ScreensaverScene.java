package com.fixbyte.screensaver;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * Что рисует заставка: логотип и фон.
 *
 * @param backgroundImage картинка фона или {@code null}, если фон — сплошной цвет
 */
public record ScreensaverScene(BufferedImage logo, Color backgroundColor, BufferedImage backgroundImage) {

    /** Собирает сцену из настроек; если пользовательский файл пропал, берётся значение по умолчанию. */
    public static ScreensaverScene load(ScreensaverSettings settings) throws IOException {
        BufferedImage logo = settings.customLogo() ? Images.readOrNull(UserAssets.logoFile()) : null;
        if (logo == null) {
            logo = Images.loadDefaultLogo();
        }
        BufferedImage background = settings.backgroundMode() == ScreensaverSettings.BackgroundMode.IMAGE
                ? Images.readOrNull(UserAssets.backgroundFile())
                : null;
        return new ScreensaverScene(logo, new Color(settings.backgroundColorRgb()), background);
    }
}
