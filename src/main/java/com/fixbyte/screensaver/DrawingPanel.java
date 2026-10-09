package com.fixbyte.screensaver;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class DrawingPanel extends JPanel {

    /**
     * Ширина «эталонного» экрана. Размер логотипа и скорость пересчитываются относительно неё,
     * поэтому превью выглядит как уменьшенная копия настоящего экрана.
     */
    private static final double REFERENCE_SCREEN_WIDTH = 1920.0;
    /** Логотип занимает не больше трети ширины/высоты экрана. */
    private static final double LOGO_MAX_FRACTION = 1.0 / 3.0;
    /** Настройка скорости задана в px за кадр при 60 FPS на эталонном экране. */
    private static final double REFERENCE_FPS = 60.0;
    private static final double MAX_FRAME_DT_SEC = 0.1;
    private static final Font TEXT_FONT = new Font("Arial", Font.PLAIN, 16);
    private static final Color TEXT_SHADOW = new Color(0, 0, 0, 160);
    private static final String EXIT_HINT = "Нажмите клавишу, кликните или сдвиньте мышь для выхода";
    private static final int TEXT_MARGIN = 10;

    private final boolean previewMode;
    private final String versionLabel;
    private final LogoMotion motion = new LogoMotion(new Random());
    private ScreensaverScene scene;
    private ScreensaverSettings settings;
    private BufferedImage scaledLogo;
    private BufferedImage scaledBackground;
    private long lastFrameNanos;

    public DrawingPanel(ScreensaverScene scene, ScreensaverSettings settings, boolean previewMode, String versionLabel) {
        this.scene = scene;
        this.settings = settings;
        this.previewMode = previewMode;
        this.versionLabel = versionLabel;
        setOpaque(true);
    }

    /** Меняет картинки и настройки на лету (живое превью в окне настроек). */
    public void setContent(ScreensaverScene newScene, ScreensaverSettings newSettings) {
        if (newScene.logo() != scene.logo()) {
            scaledLogo = null;
        }
        if (newScene.backgroundImage() != scene.backgroundImage()) {
            scaledBackground = null;
        }
        scene = newScene;
        settings = newSettings;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        int width = getWidth();
        int height = getHeight();

        g2d.setColor(scene.backgroundColor());
        g2d.fillRect(0, 0, width, height);
        BufferedImage background = currentBackground();
        if (background != null) {
            g2d.drawImage(background, (width - background.getWidth()) / 2, (height - background.getHeight()) / 2, null);
        }

        BufferedImage logo = currentLogo();
        if (logo != null && motion.isPlaced()) {
            g2d.drawImage(logo, (int) Math.round(motion.x()), (int) Math.round(motion.y()), null);
        }

        if (!previewMode) {
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setFont(TEXT_FONT);
            FontMetrics metrics = g2d.getFontMetrics();
            int baseline = Math.max(metrics.getAscent(), height - TEXT_MARGIN);
            if (settings.showExitHint()) {
                drawText(g2d, EXIT_HINT, TEXT_MARGIN, baseline);
            }
            if (versionLabel != null) {
                int x = Math.max(TEXT_MARGIN, width - metrics.stringWidth(versionLabel) - TEXT_MARGIN);
                drawText(g2d, versionLabel, x, baseline);
            }
        }
    }

    /** Тень делает текст читаемым на светлых фоновых картинках. */
    private static void drawText(Graphics2D g2d, String text, int x, int y) {
        g2d.setColor(TEXT_SHADOW);
        g2d.drawString(text, x + 1, y + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(text, x, y);
    }

    public void updatePosition() {
        long now = System.nanoTime();
        double dtSec = lastFrameNanos == 0 ? 0 : Math.min(MAX_FRAME_DT_SEC, (now - lastFrameNanos) / 1e9);
        lastFrameNanos = now;

        BufferedImage logo = currentLogo();
        if (logo == null) {
            return;
        }
        double speed = settings.logoSpeedPxPerFrame() * REFERENCE_FPS * (getWidth() / REFERENCE_SCREEN_WIDTH);
        motion.step(dtSec, speed, getWidth(), getHeight(), logo.getWidth(), logo.getHeight());
    }

    private BufferedImage currentLogo() {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }

        BufferedImage source = scene.logo();
        double scale = Math.min(Math.min(1.0, width / REFERENCE_SCREEN_WIDTH), Math.min(
                width * LOGO_MAX_FRACTION / source.getWidth(),
                height * LOGO_MAX_FRACTION / source.getHeight()));
        int targetWidth = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int targetHeight = Math.max(1, (int) Math.round(source.getHeight() * scale));
        if (scaledLogo == null || scaledLogo.getWidth() != targetWidth || scaledLogo.getHeight() != targetHeight) {
            scaledLogo = Images.scale(source, targetWidth, targetHeight);
        }
        return scaledLogo;
    }

    /** Фоновая картинка в режиме «cover»: заполняет панель целиком, лишнее обрезается по краям. */
    private BufferedImage currentBackground() {
        BufferedImage source = scene.backgroundImage();
        int width = getWidth();
        int height = getHeight();
        if (source == null || width <= 0 || height <= 0) {
            return null;
        }

        double scale = Math.max((double) width / source.getWidth(), (double) height / source.getHeight());
        int targetWidth = Math.max(width, (int) Math.ceil(source.getWidth() * scale));
        int targetHeight = Math.max(height, (int) Math.ceil(source.getHeight() * scale));
        if (scaledBackground == null
                || scaledBackground.getWidth() != targetWidth || scaledBackground.getHeight() != targetHeight) {
            scaledBackground = Images.scale(source, targetWidth, targetHeight);
        }
        return scaledBackground;
    }
}
