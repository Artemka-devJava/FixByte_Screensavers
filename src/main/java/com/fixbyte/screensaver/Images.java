package com.fixbyte.screensaver;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

final class Images {

    private static final String DEFAULT_LOGO_RESOURCE = "/logo.png";

    private Images() {
    }

    static BufferedImage loadDefaultLogo() throws IOException {
        try (InputStream resourceStream = Images.class.getResourceAsStream(DEFAULT_LOGO_RESOURCE)) {
            if (resourceStream == null) {
                throw new IOException("Ресурс " + DEFAULT_LOGO_RESOURCE + " не найден");
            }
            BufferedImage image = ImageIO.read(resourceStream);
            if (image == null) {
                throw new IOException("Не удалось декодировать " + DEFAULT_LOGO_RESOURCE);
            }
            return toArgb(image);
        }
    }

    static BufferedImage read(Path file) throws IOException {
        BufferedImage image = ImageIO.read(file.toFile());
        if (image == null) {
            throw new IOException("Формат файла не поддерживается: " + file.getFileName());
        }
        return toArgb(image);
    }

    /** Читает пользовательскую картинку; при отсутствии или повреждении файла возвращает null. */
    @SuppressWarnings("CallToPrintStackTrace")
    static BufferedImage readOrNull(Path file) {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try {
            return read(file);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    /** 16-битные PNG и JPEG читаются в форматах, которые Java2D рисует медленно, приводим к ARGB. */
    static BufferedImage toArgb(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_INT_ARGB) {
            return image;
        }
        return resize(image, image.getWidth(), image.getHeight());
    }

    /** Пропорционально уменьшает изображение, чтобы оно влезло в рамку; меньшие не трогает. */
    static BufferedImage fitWithin(BufferedImage source, int maxWidth, int maxHeight) {
        double scale = Math.min(1.0, Math.min(
                (double) maxWidth / source.getWidth(),
                (double) maxHeight / source.getHeight()));
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        return scale(source, width, height);
    }

    /**
     * Масштабирует изображение. Уменьшение идёт ступенчатым делением пополам: одно билинейное
     * сжатие в 10+ раз (превью Windows) даёт заметные артефакты.
     */
    static BufferedImage scale(BufferedImage source, int width, int height) {
        if (width == source.getWidth() && height == source.getHeight()) {
            return source;
        }
        BufferedImage current = source;
        int currentWidth = source.getWidth();
        int currentHeight = source.getHeight();
        while (currentWidth != width || currentHeight != height) {
            currentWidth = Math.max(width, currentWidth / 2);
            currentHeight = Math.max(height, currentHeight / 2);
            current = resize(current, currentWidth, currentHeight);
        }
        return current;
    }

    private static BufferedImage resize(BufferedImage source, int width, int height) {
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = result.createGraphics();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.drawImage(source, 0, 0, width, height, null);
        } finally {
            g2d.dispose();
        }
        return result;
    }
}
