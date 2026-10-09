package com.fixbyte.screensaver;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Пользовательские логотип и фон. Выбранные файлы копируются в профиль пользователя,
 * чтобы заставка не ломалась, если исходник переместят или удалят.
 */
final class UserAssets {

    private static final int MAX_LOGO_SIDE = 1024;
    private static final int MAX_BACKGROUND_WIDTH = 3840;
    private static final int MAX_BACKGROUND_HEIGHT = 2160;
    private static final float JPEG_QUALITY = 0.92f;

    private UserAssets() {
    }

    static Path dataDir() {
        String appData = System.getenv("APPDATA");
        Path base = appData != null && !appData.isBlank()
                ? Path.of(appData)
                : Path.of(System.getProperty("user.home"), ".config");
        return base.resolve("FixByte").resolve("Screensaver");
    }

    static Path logoFile() {
        return dataDir().resolve("logo.png");
    }

    static Path backgroundFile() {
        return dataDir().resolve("background.jpg");
    }

    static void saveLogo(BufferedImage image) throws IOException {
        BufferedImage fitted = Images.fitWithin(image, MAX_LOGO_SIDE, MAX_LOGO_SIDE);
        Path target = logoFile();
        Path temp = prepareTemp(target);
        if (!ImageIO.write(fitted, "png", temp.toFile())) {
            throw new IOException("Нет кодировщика PNG");
        }
        commit(temp, target);
    }

    static void deleteLogo() throws IOException {
        Files.deleteIfExists(logoFile());
    }

    static void saveBackground(BufferedImage image) throws IOException {
        BufferedImage fitted = Images.fitWithin(image, MAX_BACKGROUND_WIDTH, MAX_BACKGROUND_HEIGHT);
        // JPEG не поддерживает альфа-канал: накладываем на чёрный.
        BufferedImage rgb = new BufferedImage(fitted.getWidth(), fitted.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = rgb.createGraphics();
        try {
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
            g2d.drawImage(fitted, 0, 0, null);
        } finally {
            g2d.dispose();
        }

        Path target = backgroundFile();
        Path temp = prepareTemp(target);
        writeJpeg(rgb, temp);
        commit(temp, target);
    }

    private static void writeJpeg(BufferedImage image, Path file) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        try (ImageOutputStream output = ImageIO.createImageOutputStream(file.toFile())) {
            writer.setOutput(output);
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(JPEG_QUALITY);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }

    private static Path prepareTemp(Path target) throws IOException {
        Files.createDirectories(target.getParent());
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.deleteIfExists(temp);
        return temp;
    }

    private static void commit(Path temp, Path target) throws IOException {
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
}
