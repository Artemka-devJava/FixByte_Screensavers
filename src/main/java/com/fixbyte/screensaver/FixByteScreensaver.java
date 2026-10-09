package com.fixbyte.screensaver;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public final class FixByteScreensaver {

    private FixByteScreensaver() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> run(args));
    }

    @SuppressWarnings("CallToPrintStackTrace")
    private static void run(String[] args) {
        useSystemLookAndFeel();
        ScreensaverLaunchOptions options = ScreensaverArgsParser.parse(args);
        ScreensaverSettings settings = ScreensaverSettingsStore.load();

        ScreensaverScene scene;
        try {
            if (options.mode() == ScreensaverLaunchMode.SETTINGS) {
                ScreensaverSettingsDialog.showDialog(settings);
                // Скрытый owner-фрейм Swing не даёт JVM завершиться самостоятельно.
                System.exit(0);
                return;
            }
            scene = ScreensaverScene.load(settings);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Не удалось загрузить логотип заставки.\n" + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            System.exit(1);
            return;
        }

        if (options.mode() == ScreensaverLaunchMode.PREVIEW) {
            ScreensaverWindow.openPreview(scene, settings, options.previewHandle());
            return;
        }

        String versionLabel = versionLabel();
        for (GraphicsDevice device : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            ScreensaverWindow.openFullscreen(device.getDefaultConfiguration(), scene, settings, versionLabel);
        }
    }

    static String versionLabel() {
        return "v" + appVersion() + " FixByte";
    }

    static String appVersion() {
        String version = FixByteScreensaver.class.getPackage().getImplementationVersion();
        return version != null ? version : "dev";
    }

    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            // Остаётся стандартный Metal — диалог настроек всё равно работает.
        }
    }
}
