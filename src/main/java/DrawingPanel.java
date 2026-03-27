package ru.fixbyte;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class DrawingPanel extends JPanel {

    private BufferedImage logoImage;
    private final Point position;
    private double speedX = -1.0; // Скорость по X (слева направо)
    private double speedY = -1.0; // Скорость по Y (сверху вниз)
    private final Dimension screenSize;

    public DrawingPanel() throws IOException {
        loadLogo();
        screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        position = new Point(screenSize.width - logoImage.getWidth(), screenSize.height - logoImage.getHeight()); // Нижн. прав. угол
    }

    private void loadLogo() throws IOException {
        InputStream resourceStream = getClass().getResourceAsStream("/logo.png");
        if (resourceStream == null) {
            throw new IOException("Файл изображения не найден");
        }
        logoImage = ImageIO.read(resourceStream);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.BLACK);              // ЧЁРНЫЙ ЦВЕТ
        g2d.fillRect(0, 0, screenSize.width, screenSize.height); // ЗАЛИТЬ ЭКРАН ЧЁРНЫМ
        g2d.drawImage(logoImage, position.x, position.y, this); // НАРИСОВАТЬ ЛОГОТИП НА ЭКРАНЕ

        // Добавляем надпись в левом нижнем углу
        g2d.setFont(new Font("Arial", Font.PLAIN, 16)); // Шрифт и размер
        g2d.setColor(Color.WHITE);                      // Цвет текста
        g2d.drawString("Нажмите клавишу, кликните или сдвиньте мышь для выхода", 10, screenSize.height - 10); // Надпись в левом нижнем углу
        g2d.drawString("v0.2 FixByte", screenSize.width - 100, screenSize.height - 10); // Надпись в левом нижнем углу
    }

    public void updatePosition() {
        position.x += (int) speedX; // Перемещение по горизонтали
        position.y += (int) speedY; // Перемещение по вертикали

        // Логика изменения направления при встрече с краями окна
        if (position.x <= 0 || position.x >= screenSize.width - logoImage.getWidth()) {
            speedX = -speedX; // Меняем направление по X
        }
        if (position.y <= 0 || position.y >= screenSize.height - logoImage.getHeight()) {
            speedY = -speedY; // Меняем направление по Y
        }

        // Если попали в угол, повернем только по одной оси
        if (isAtCorner()) {
            // Выбор случайного направления
            if (Math.random() < 0.5) {
                speedX = -speedX;
            } else {
                speedY = -speedY;
            }
        }
    }

    private boolean isAtCorner() {
        return (
                (position.x <= 0 && position.y <= 0) ||
                        (position.x >= screenSize.width - logoImage.getWidth() && position.y <= 0) ||
                        (position.x <= 0 && position.y >= screenSize.height - logoImage.getHeight()) ||
                        (position.x >= screenSize.width - logoImage.getWidth() && position.y >= screenSize.height - logoImage.getHeight())
        );
    }
}