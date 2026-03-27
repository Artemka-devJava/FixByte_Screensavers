import javax.swing.*;
import java.awt.*;

public final class ScreensaverSettingsDialog {

    private ScreensaverSettingsDialog() {
    }

    public static void showDialog(Component parent) {
        ScreensaverSettings current = ScreensaverSettingsStore.load();

        JSlider speedSlider = new JSlider(
                ScreensaverSettings.MIN_SPEED,
                ScreensaverSettings.MAX_SPEED,
                current.logoSpeedPxPerFrame()
        );
        speedSlider.setMajorTickSpacing(1);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);

        SpinnerNumberModel thresholdModel = new SpinnerNumberModel(
                current.mouseExitThresholdPx(),
                ScreensaverSettings.MIN_MOUSE_THRESHOLD,
                ScreensaverSettings.MAX_MOUSE_THRESHOLD,
                1
        );
        JSpinner thresholdSpinner = new JSpinner(thresholdModel);

        JCheckBox showHintCheckbox = new JCheckBox("Показывать подсказку выхода", current.showExitHint());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        form.add(new JLabel("Скорость логотипа:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        form.add(speedSlider, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Порог сдвига мыши (px):"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(thresholdSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        form.add(showHintCheckbox, gbc);

        String[] options = {"Сохранить", "Отмена"};
        int result = JOptionPane.showOptionDialog(
                parent,
                form,
                "Настройки заставки",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (result == JOptionPane.OK_OPTION) {
            ScreensaverSettings updated = new ScreensaverSettings(
                    speedSlider.getValue(),
                    thresholdModel.getNumber().intValue(),
                    showHintCheckbox.isSelected()
            ).normalized();
            ScreensaverSettingsStore.save(updated);
        }
    }
}

