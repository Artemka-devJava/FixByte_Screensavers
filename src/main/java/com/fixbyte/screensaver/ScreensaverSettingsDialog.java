package com.fixbyte.screensaver;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public final class ScreensaverSettingsDialog extends JDialog {

    private static final Dimension PREVIEW_SIZE = new Dimension(384, 216);
    private static final int PREVIEW_FRAME_MS = 16;
    private static final int SWATCH_SIZE = 14;

    private final BufferedImage defaultLogo;
    private final JSlider speedSlider;
    private final SpinnerNumberModel thresholdModel;
    private final JCheckBox showHintCheckbox;
    private final JRadioButton colorBackgroundRadio = new JRadioButton("Цвет");
    private final JRadioButton imageBackgroundRadio = new JRadioButton("Картинка");
    private final JButton colorButton = new JButton("Выбрать цвет…");
    private final JLabel backgroundImageLabel = new JLabel();
    private final JLabel logoLabel = new JLabel();
    private final JButton resetLogoButton = new JButton("Стандартный");
    private final DrawingPanel previewPanel;
    private final Timer previewTimer;

    private Color backgroundColor;
    /** Выбранная картинка фона; null — ещё не выбиралась. */
    private BufferedImage backgroundImage;
    private boolean backgroundImageChanged;
    /** Пользовательский логотип; null — стандартный. */
    private BufferedImage customLogo;
    private boolean logoChanged;
    private File lastDirectory;

    private ScreensaverSettingsDialog(ScreensaverSettings current) throws IOException {
        super((Frame) null, "Настройки заставки FixByte", true);
        defaultLogo = Images.loadDefaultLogo();
        customLogo = current.customLogo() ? Images.readOrNull(UserAssets.logoFile()) : null;
        // Картинку фона читаем даже в режиме «цвет», чтобы при переключении не выбирать файл заново.
        backgroundImage = Images.readOrNull(UserAssets.backgroundFile());
        backgroundColor = new Color(current.backgroundColorRgb());

        speedSlider = new JSlider(ScreensaverSettings.MIN_SPEED, ScreensaverSettings.MAX_SPEED,
                current.logoSpeedPxPerFrame());
        speedSlider.setMajorTickSpacing(1);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);
        speedSlider.addChangeListener(e -> refreshPreview());

        thresholdModel = new SpinnerNumberModel(current.mouseExitThresholdPx(),
                ScreensaverSettings.MIN_MOUSE_THRESHOLD, ScreensaverSettings.MAX_MOUSE_THRESHOLD, 1);
        showHintCheckbox = new JCheckBox("Показывать подсказку выхода", current.showExitHint());

        ButtonGroup backgroundGroup = new ButtonGroup();
        backgroundGroup.add(colorBackgroundRadio);
        backgroundGroup.add(imageBackgroundRadio);
        boolean imageMode = current.backgroundMode() == ScreensaverSettings.BackgroundMode.IMAGE
                && backgroundImage != null;
        (imageMode ? imageBackgroundRadio : colorBackgroundRadio).setSelected(true);
        colorBackgroundRadio.addActionListener(e -> refreshPreview());
        imageBackgroundRadio.addActionListener(e -> onImageBackgroundSelected());
        colorButton.addActionListener(e -> chooseColor());
        resetLogoButton.addActionListener(e -> resetLogo());

        previewPanel = new DrawingPanel(currentScene(), currentSettings(), true, null);
        previewPanel.setPreferredSize(PREVIEW_SIZE);
        previewTimer = new Timer(PREVIEW_FRAME_MS, e -> {
            previewPanel.updatePosition();
            previewPanel.repaint();
        });

        setContentPane(buildContent());
        refreshPreview();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                previewTimer.stop();
            }
        });
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /** Показывает модальное окно настроек и возвращается после его закрытия. */
    public static void showDialog(ScreensaverSettings current) throws IOException {
        ScreensaverSettingsDialog dialog = new ScreensaverSettingsDialog(current);
        dialog.previewTimer.start();
        dialog.setVisible(true);
    }

    private JPanel buildContent() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        previewPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(previewPanel, gbc);
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        addRow(form, gbc, 1, "Скорость логотипа:", speedSlider);
        addRow(form, gbc, 2, "Порог сдвига мыши (px):", new JSpinner(thresholdModel));

        JButton chooseBackgroundButton = new JButton("Выбрать файл…");
        chooseBackgroundButton.addActionListener(e -> chooseBackgroundImage());
        addRow(form, gbc, 3, "Фон:", row(colorBackgroundRadio, colorButton));
        addRow(form, gbc, 4, "", row(imageBackgroundRadio, chooseBackgroundButton, backgroundImageLabel));

        JButton chooseLogoButton = new JButton("Выбрать файл…");
        chooseLogoButton.addActionListener(e -> chooseLogo());
        addRow(form, gbc, 5, "Логотип:", row(chooseLogoButton, resetLogoButton, logoLabel));

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        form.add(showHintCheckbox, gbc);

        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> save());
        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(saveButton);

        JLabel versionLabel = new JLabel("Версия " + FixByteScreensaver.appVersion());
        versionLabel.setForeground(Color.GRAY);
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.add(versionLabel, BorderLayout.WEST);
        buttons.add(row(saveButton, cancelButton), BorderLayout.EAST);
        gbc.gridy = 7;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 4, 0, 4);
        form.add(buttons, gbc);
        return form;
    }

    private static void addRow(JPanel form, GridBagConstraints gbc, int y, String label, JComponent component) {
        gbc.gridy = y;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(component, gbc);
    }

    private static JPanel row(JComponent... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (JComponent component : components) {
            panel.add(component);
        }
        return panel;
    }

    private ScreensaverSettings currentSettings() {
        boolean imageMode = imageBackgroundRadio.isSelected() && backgroundImage != null;
        return new ScreensaverSettings(
                speedSlider.getValue(),
                thresholdModel.getNumber().intValue(),
                showHintCheckbox.isSelected(),
                imageMode ? ScreensaverSettings.BackgroundMode.IMAGE : ScreensaverSettings.BackgroundMode.COLOR,
                backgroundColor.getRGB(),
                customLogo != null
        ).normalized();
    }

    private ScreensaverScene currentScene() {
        BufferedImage background = imageBackgroundRadio.isSelected() ? backgroundImage : null;
        return new ScreensaverScene(customLogo != null ? customLogo : defaultLogo, backgroundColor, background);
    }

    private void refreshPreview() {
        previewPanel.setContent(currentScene(), currentSettings());
        colorButton.setIcon(new ColorSwatch(backgroundColor));
        backgroundImageLabel.setText(backgroundImage == null ? "не выбрана" : "выбрана");
        logoLabel.setText(customLogo == null ? "стандартный" : "свой");
        resetLogoButton.setEnabled(customLogo != null);
    }

    private void chooseColor() {
        Color chosen = JColorChooser.showDialog(this, "Цвет фона", backgroundColor);
        if (chosen != null) {
            backgroundColor = chosen;
            colorBackgroundRadio.setSelected(true);
            refreshPreview();
        }
    }

    private void onImageBackgroundSelected() {
        if (backgroundImage == null) {
            chooseBackgroundImage();
            if (backgroundImage == null) {
                colorBackgroundRadio.setSelected(true);
            }
        }
        refreshPreview();
    }

    private void chooseBackgroundImage() {
        BufferedImage image = chooseImage("Картинка для фона");
        if (image != null) {
            backgroundImage = image;
            backgroundImageChanged = true;
            imageBackgroundRadio.setSelected(true);
        }
        refreshPreview();
    }

    private void chooseLogo() {
        BufferedImage image = chooseImage("Логотип");
        if (image != null) {
            customLogo = image;
            logoChanged = true;
        }
        refreshPreview();
    }

    private void resetLogo() {
        customLogo = null;
        logoChanged = true;
        refreshPreview();
    }

    private BufferedImage chooseImage(String title) {
        JFileChooser chooser = new JFileChooser(lastDirectory);
        chooser.setDialogTitle(title);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Изображения (PNG, JPG, GIF, BMP)", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        lastDirectory = chooser.getCurrentDirectory();
        try {
            return Images.read(chooser.getSelectedFile().toPath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось открыть изображение:\n" + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void save() {
        try {
            if (logoChanged) {
                if (customLogo != null) {
                    UserAssets.saveLogo(customLogo);
                } else {
                    UserAssets.deleteLogo();
                }
            }
            if (backgroundImageChanged && backgroundImage != null) {
                UserAssets.saveBackground(backgroundImage);
            }
            ScreensaverSettingsStore.save(currentSettings());
            dispose();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось сохранить настройки:\n" + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private record ColorSwatch(Color color) implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(color);
            g.fillRect(x, y, SWATCH_SIZE, SWATCH_SIZE);
            g.setColor(Color.GRAY);
            g.drawRect(x, y, SWATCH_SIZE - 1, SWATCH_SIZE - 1);
        }

        @Override
        public int getIconWidth() {
            return SWATCH_SIZE;
        }

        @Override
        public int getIconHeight() {
            return SWATCH_SIZE;
        }
    }
}
