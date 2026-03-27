package ru.fixbyte;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.io.IOException;


public class FixByteScreensaver extends JFrame implements KeyListener, MouseListener, MouseMotionListener {

    private static final int EXIT_MOVE_THRESHOLD_PX = 4;
    private static final int ARM_MOUSE_EXIT_DELAY_MS = 300;

    private final DrawingPanel drawingPanel;
    private Point initialMousePoint;
    private boolean mouseExitArmed;
    private boolean exiting;

    public FixByteScreensaver() throws IOException {
        drawingPanel = new DrawingPanel();
        add(drawingPanel);
        initializeUI();
        configureMovement();
        armMouseExitAfterStartup();
        addKeyListener(this); // Добавляем обработчик событий клавиатуры
        drawingPanel.addMouseListener(this);
        drawingPanel.addMouseMotionListener(this);
        setFocusable(true); // Обязательно делаем окно принимающим фокус
        requestFocusInWindow(); // Получаем фокус окна для обработки событий клавиатуры
    }

    @SuppressWarnings("CallToPrintStackTrace")
    private static void run() {
        try {
            new FixByteScreensaver();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Ошибка загрузки изображения!\nПроверьте правильность пути.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void initializeUI() {
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        toolkit.getScreenSize();
        setUndecorated(true);                     // Без границ окна
        setExtendedState(Frame.MAXIMIZED_BOTH);  // Полноэкранный режим
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR)); // Обычный курсор
        setVisible(true);
    }

    private void configureMovement() {
        // Перерисовываем панель
        Timer timer = new Timer(16, e -> {
            drawingPanel.updatePosition(); // Обновляем позицию логотипа
            drawingPanel.repaint();        // Перерисовываем панель
        });
        timer.start();
    }

    // Реализация методов интерфейса KeyListener
    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        exitScreensaver();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FixByteScreensaver::run);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        exitScreensaver();
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {
        exitScreensaver();
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        handleMouseMovementExit(e);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        handleMouseMovementExit(e);
    }

    private void exitScreensaver() {
        if (exiting) {
            return;
        }
        exiting = true;
        dispose();
        System.exit(0);
    }

    private void armMouseExitAfterStartup() {
        PointerInfo pointerInfo = MouseInfo.getPointerInfo();
        if (pointerInfo != null) {
            initialMousePoint = pointerInfo.getLocation();
        }

        Timer armTimer = new Timer(ARM_MOUSE_EXIT_DELAY_MS, e -> mouseExitArmed = true);
        armTimer.setRepeats(false);
        armTimer.start();
    }

    private void handleMouseMovementExit(MouseEvent e) {
        if (!mouseExitArmed) {
            return;
        }

        Point currentPoint = e.getLocationOnScreen();
        if (initialMousePoint == null) {
            initialMousePoint = currentPoint;
            return;
        }

        int dx = Math.abs(currentPoint.x - initialMousePoint.x);
        int dy = Math.abs(currentPoint.y - initialMousePoint.y);
        if (dx >= EXIT_MOVE_THRESHOLD_PX || dy >= EXIT_MOVE_THRESHOLD_PX) {
            exitScreensaver();
        }
    }
}