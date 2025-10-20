package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ThreadLocalRandom;

public class Person extends JPanel {
    public static final int WIDTH = 36, HEIGHT = 60;


    private volatile int x, y;
    private volatile boolean running = true;

    private int speed = 3;
    private Rectangle moveBounds = new Rectangle(0, 0, 1200, 800);

    private final Image image;
    private Thread mover;

    private volatile int dx = 0, dy = 0;

    public Person(Rectangle moveArea) {
        this.moveBounds = new Rectangle(moveArea);

        this.x = ThreadLocalRandom.current().nextInt(
                moveBounds.x, moveBounds.x + Math.max(1, moveBounds.width - WIDTH));
        this.y = ThreadLocalRandom.current().nextInt(
                moveBounds.y, moveBounds.y + Math.max(1, moveBounds.height - HEIGHT));

        image = new ImageIcon(getClass().getResource("/person.png")).getImage();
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

    public void setSpeed(int speed) {
        this.speed = Math.max(1, speed);
    }

    public void stop() {
        running = false;
        if (mover != null) mover.interrupt();
    }

    private void startMovementThread() {
        mover = new Thread(() -> {
            try {
                final int frameMs = 16;

                if (dx == 0) dx = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
                dy = 0;

                while (running) {
                    x += dx * speed;

                    int minX = moveBounds.x;
                    int maxX = moveBounds.x + moveBounds.width - WIDTH;
                    if (x < minX) {
                        x = minX;
                        dx = 1;
                    } else if (x > maxX) {
                        x = maxX;
                        dx = -1;
                    }

                    int minY = moveBounds.y;
                    int maxY = moveBounds.y + moveBounds.height - HEIGHT;
                    if (y < minY) y = minY;
                    if (y > maxY) y = maxY;

                    applyBoundsOnEDT();
                    Thread.sleep(frameMs);
                }
            } catch (InterruptedException ignored) { /* stop requested */ }
        }, "PersonMover");
        mover.setDaemon(true);
        mover.start();
    }



    private void pickRandomDirection() {
        if(ThreadLocalRandom.current().nextBoolean()){
            dx=1;
        }else {
            dx=-1;
        }
        dy=0;

    }

    private void clampToBounds() {
        x = Math.max(moveBounds.x, Math.min(moveBounds.x + moveBounds.width - WIDTH, x));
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
