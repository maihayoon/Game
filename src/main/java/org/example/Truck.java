package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public class Truck extends JPanel {

    public static final int WIDTH = 150, HEIGHT = 100;

    private volatile int x = 400, y = 600;
    private volatile boolean up, down, left, right;
    private int speed = 6;

    private volatile boolean running = true;
    private Thread mover;

    private Rectangle moveBounds = new Rectangle(0, 0, 1200, 800);
    private final Image image;

    public Truck() {
        image = new ImageIcon(getClass().getResource("/truck.png")).getImage();
        setLayout(null);
        setOpaque(false);
        setBounds(x, y, WIDTH, HEIGHT);
        startMovementThread();
    }

    public void setMovementBounds(Rectangle r) {
        this.moveBounds = new Rectangle(r);
        clampToBounds();
        applyBoundsOnEDT();
    }

    public void setSpeed(int speed) { this.speed = Math.max(1, speed); }

    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP    -> up    = true;
            case KeyEvent.VK_DOWN  -> down  = true;
            case KeyEvent.VK_LEFT  -> left  = true;
            case KeyEvent.VK_RIGHT -> right = true;
        }
    }

    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP    -> up    = false;
            case KeyEvent.VK_DOWN  -> down  = false;
            case KeyEvent.VK_LEFT  -> left  = false;
            case KeyEvent.VK_RIGHT -> right = false;
        }
    }

    public void stop() {
        running = false;
        if (mover != null) mover.interrupt();
    }

    private void startMovementThread() {
        mover = new Thread(() -> {
            try {
                final int frameMs = 16; // ~60 FPS
                while (running) {
                    int dx = (right ? speed : 0) - (left ? speed : 0);
                    int dy = (down  ? speed : 0) - (up   ? speed : 0);

                    if ((dx | dy) != 0) {
                        x += dx;
                        y += dy;
                        clampToBounds();
                        applyBoundsOnEDT();
                    }
                    Thread.sleep(frameMs);
                }
            } catch (InterruptedException ignore) { /* stop requested */ }
        }, "TruckMover");
        mover.setDaemon(true);
        mover.start();
    }

    private void clampToBounds() {
        x = Math.max(moveBounds.x, Math.min(moveBounds.x + moveBounds.width  - WIDTH,  x));
        y = Math.max(moveBounds.y, Math.min(moveBounds.y + moveBounds.height - HEIGHT, y));
    }

    private void applyBoundsOnEDT() {
        SwingUtilities.invokeLater(() -> {
            setBounds(x, y, WIDTH, HEIGHT);
            revalidate();
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
    }
}
