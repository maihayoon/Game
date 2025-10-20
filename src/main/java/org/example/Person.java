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

        // מיקום התחלתי רנדומלי בתוך התחום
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

    /** לא חובה, אבל שימושי אם תרצי לשנות תחום תנועה בהמשך */
    public void setMovementBounds(Rectangle r) {
        this.moveBounds = new Rectangle(r);
        clampToBounds();
        applyBoundsOnEDT();
    }

    /** מהירות הליכה (פיקסלים לפריים) */
    public void setSpeed(int speed) {
        this.speed = Math.max(1, speed);
    }

    /** עצירה נקייה של ה-Thread */
    public void stop() {
        running = false;
        if (mover != null) mover.interrupt();
    }

    private void startMovementThread() {
        mover = new Thread(() -> {
            try {
                final int frameMs = 16; // ~60fps

                // כיוון התחלתי פעם אחת (אם עוד לא נקבע)
                if (dx == 0) dx = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
                dy = 0; // אופקי בלבד

                while (running) {
                    // תנועה אופקית בלבד
                    x += dx * speed;

                    // באונס בקצוות האופקיים
                    int minX = moveBounds.x;
                    int maxX = moveBounds.x + moveBounds.width - WIDTH;
                    if (x < minX) {
                        x = minX;
                        dx = 1;   // פנה ימינה
                    } else if (x > maxX) {
                        x = maxX;
                        dx = -1;  // פנה שמאלה
                    }

                    // y לא זז – רק מבטיחים שהוא חוקי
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

//        // בוחרים dx,dy מתוך {-1,0,1} למעט (0,0)
//        int ndx, ndy;
//        do {
//            ndx = ThreadLocalRandom.current().nextInt(-1, 2);
//            ndy = ThreadLocalRandom.current().nextInt(-1, 2);
//        } while (ndx == 0 && ndy == 0);
//        dx = ndx;
//        dy = ndy;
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
