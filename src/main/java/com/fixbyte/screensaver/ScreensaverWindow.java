package com.fixbyte.screensaver;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;
import java.awt.image.BufferedImage;


public class ScreensaverWindow extends JFrame implements KeyListener, MouseListener, MouseMotionListener, WindowFocusListener {

    private static final int TIMER_DELAY_MS = 16;
    private static final int ARM_MOUSE_EXIT_DELAY_MS = 300;
    private static final Dimension PREVIEW_SIZE = new Dimension(360, 240);

    private final DrawingPanel drawingPanel;
    private final int exitMoveThresholdPx;
    private final boolean exitByInputEnabled;
    private final WindowsPreviewEmbedder previewEmbedder;
    private Point initialMousePoint;
    private boolean mouseExitArmed;
    private boolean exiting;
    private Timer timer;

    private ScreensaverWindow(GraphicsConfiguration screen, DrawingPanel drawingPanel, ScreensaverSettings settings,
                              boolean previewMode, String previewHandle) {
        super(screen);
        this.drawingPanel = drawingPanel;
        exitMoveThresholdPx = settings.mouseExitThresholdPx();
        exitByInputEnabled = !previewMode;

        add(drawingPanel);
        initializeUI(screen, previewMode, previewHandle);
        previewEmbedder = previewMode
                ? WindowsPreviewEmbedder.tryEmbed(this, previewHandle)
                : WindowsPreviewEmbedder.disabled();
        configureMovement();

        if (exitByInputEnabled) {
            armMouseExitAfterStartup();
            addWindowFocusListener(this);
        }

        addKeyListener(this);
        drawingPanel.addMouseListener(this);
        drawingPanel.addMouseMotionListener(this);
        setFocusable(true);
        requestFocusInWindow();
    }

    public static void openFullscreen(GraphicsConfiguration screen, ScreensaverScene scene,
                                      ScreensaverSettings settings, String versionLabel) {
        DrawingPanel panel = new DrawingPanel(scene, settings, false, versionLabel);
        new ScreensaverWindow(screen, panel, settings, false, null);
    }

    public static void openPreview(ScreensaverScene scene, ScreensaverSettings settings, String handle) {
        DrawingPanel panel = new DrawingPanel(scene, settings, true, null);
        ScreensaverWindow preview = new ScreensaverWindow(null, panel, settings, true, handle);
        if (!preview.previewEmbedder.isEmbedded()) {
            String title = "FixByte Preview";
            if (handle != null && !handle.isBlank()) {
                title += " (HWND: " + handle + ")";
            }
            preview.setTitle(title);
        }
    }

    private void initializeUI(GraphicsConfiguration screen, boolean previewMode, String previewHandle) {
        boolean hasPreviewHandle = previewHandle != null && !previewHandle.isBlank();
        setUndecorated(!previewMode || hasPreviewHandle);
        if (previewMode) {
            setSize(PREVIEW_SIZE);
            setLocationRelativeTo(null);
            setAlwaysOnTop(false);
        } else {
            // Явные границы монитора надёжнее MAXIMIZED_BOTH: тот оставляет поверх панель задач.
            setBounds(screen.getBounds());
            setAlwaysOnTop(true);
            hideMouseCursor();
        }

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void hideMouseCursor() {
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        BufferedImage transparent = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Cursor invisibleCursor = toolkit.createCustomCursor(transparent, new Point(0, 0), "invisible");
        setCursor(invisibleCursor);
    }

    private void configureMovement() {
        timer = new Timer(TIMER_DELAY_MS, e -> {
            if (!previewEmbedder.isHostAlive()) {
                shutdown(false);
                return;
            }
            previewEmbedder.syncBoundsIfEmbedded();
            drawingPanel.updatePosition();
            drawingPanel.repaint();
        });
        timer.start();
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        exitScreensaver();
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
        if (!exitByInputEnabled) {
            return;
        }
        shutdown(true);
    }

    private void shutdown(boolean forceExit) {
        if (exiting) {
            return;
        }
        exiting = true;
        if (timer != null) {
            timer.stop();
        }
        dispose();
        if (forceExit) {
            System.exit(0);
            return;
        }
        if (previewEmbedder.isEmbedded()) {
            System.exit(0);
        }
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
        if (!exitByInputEnabled || !mouseExitArmed) {
            return;
        }

        Point currentPoint = e.getLocationOnScreen();
        if (initialMousePoint == null) {
            initialMousePoint = currentPoint;
            return;
        }

        int dx = Math.abs(currentPoint.x - initialMousePoint.x);
        int dy = Math.abs(currentPoint.y - initialMousePoint.y);
        if (dx >= exitMoveThresholdPx || dy >= exitMoveThresholdPx) {
            exitScreensaver();
        }
    }

    @Override
    public void windowGainedFocus(WindowEvent e) {
    }

    @Override
    public void windowLostFocus(WindowEvent e) {
        // При нескольких мониторах фокус переходит между нашими окнами при старте — это не повод выходить.
        if (e.getOppositeWindow() instanceof ScreensaverWindow) {
            return;
        }
        exitScreensaver();
    }
}
