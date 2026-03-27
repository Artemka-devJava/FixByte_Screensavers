import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class DrawingPanel extends JPanel {

    private final BufferedImage logoImage;
    private final Point position;
    private double speedX;
    private double speedY;
    private final ScreensaverSettings settings;
    private final boolean previewMode;

    public DrawingPanel(ScreensaverSettings settings, boolean previewMode) throws IOException {
        this.settings = settings;
        this.previewMode = previewMode;
        logoImage = loadLogo();
        position = new Point(0, 0);
        double speed = Math.max(1, settings.logoSpeedPxPerFrame());
        speedX = speed;
        speedY = speed;
    }

    private BufferedImage loadLogo() throws IOException {
        InputStream resourceStream = getClass().getResourceAsStream("/logo.png");
        if (resourceStream == null) {
            throw new IOException("Файл изображения не найден");
        }
        return ImageIO.read(resourceStream);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        int width = getWidth();
        int height = getHeight();

        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, width, height);
        g2d.drawImage(logoImage, position.x, position.y, this);

        if (!previewMode) {
            g2d.setFont(new Font("Arial", Font.PLAIN, 16));
            g2d.setColor(Color.WHITE);
            if (settings.showExitHint()) {
                g2d.drawString("Нажмите клавишу, кликните или сдвиньте мышь для выхода", 10, Math.max(20, height - 10));
            }
            g2d.drawString("v1.0 FixByte", Math.max(10, width - 110), Math.max(20, height - 10));
        }
    }

    public void updatePosition() {
        int width = getWidth();
        int height = getHeight();
        if (width <= logoImage.getWidth() || height <= logoImage.getHeight()) {
            return;
        }

        position.x += (int) speedX;
        position.y += (int) speedY;

        int maxX = width - logoImage.getWidth();
        int maxY = height - logoImage.getHeight();

        if (position.x <= 0 || position.x >= maxX) {
            speedX = -speedX;
            position.x = Math.max(0, Math.min(position.x, maxX));
        }
        if (position.y <= 0 || position.y >= maxY) {
            speedY = -speedY;
            position.y = Math.max(0, Math.min(position.y, maxY));
        }

        if (isAtCorner(maxX, maxY)) {
            if (Math.random() < 0.5) {
                speedX = -speedX;
            } else {
                speedY = -speedY;
            }
        }
    }

    private boolean isAtCorner(int maxX, int maxY) {
        return (
                (position.x <= 0 && position.y <= 0) ||
                        (position.x >= maxX && position.y <= 0) ||
                        (position.x <= 0 && position.y >= maxY) ||
                        (position.x >= maxX && position.y >= maxY)
        );
    }
}