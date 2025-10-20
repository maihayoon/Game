package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class StartGame extends JPanel {
    public static final int WIDTH = 1200;
    public static final int HEIGHT = 800;

    // טווחים רנדומליים
    private static final int MIN_PEOPLE = 5, MAX_PEOPLE = 10;          // כולל
    private static final int MIN_BAGS   = 10, MAX_BAGS   = 20;         // כולל

    private Image backgroundImg;
    private final JFrame theBord;
    private Truck truck;

    private final List<Person> people = new ArrayList<>();
    private final List<GarbageBag> garbageBags = new ArrayList<>();

    private volatile boolean running = true;
    private JLabel scoreLabel;
    private int score = 0;

    // === חיים (לבבות) ===
    private JLabel livesLabel;
    private int lives = 3;
    private long lastHitAt = 0L;
    private static final long HIT_COOLDOWN_MS = 900;

    private Thread collisionThread;

    public StartGame(JFrame window) {
        this.theBord = window;

        setBackground(Color.gray);
        backgroundImg = new ImageIcon(getClass().getResource("/game_background.png")).getImage();
        setLayout(null);
        setBounds(0, 0, WIDTH, HEIGHT);

        // משאית
        truck = new Truck();
        add(truck);

        // --- רנדומליות: בחירת כמויות לכל ריצה ---
        int peopleCount = ThreadLocalRandom.current().nextInt(MIN_PEOPLE, MAX_PEOPLE + 1);
        int bagsCount   = ThreadLocalRandom.current().nextInt(MIN_BAGS,   MAX_BAGS   + 1);

        // שקיות
        spawnBags(bagsCount);

        // אנשים
        spawnPeople(peopleCount);

        // תצוגת ניקוד
        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(scoreLabel.getFont().deriveFont(Font.BOLD, 20f));
        scoreLabel.setBounds(20, 20, 200, 30);
        add(scoreLabel);

        // תצוגת לבבות
        livesLabel = new JLabel("❤️❤️❤️");
        livesLabel.setForeground(Color.PINK);
        livesLabel.setFont(livesLabel.getFont().deriveFont(Font.BOLD, 24f));
        livesLabel.setBounds(20, 50, 200, 30);
        add(livesLabel);

        // קלט מקלדת
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyPressed(java.awt.event.KeyEvent e)  { truck.keyPressed(e); }
            @Override public void keyReleased(java.awt.event.KeyEvent e) { truck.keyReleased(e); }
        });
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) { requestFocusInWindow(); }
        });
        SwingUtilities.invokeLater(this::requestFocusInWindow);

        // Thread התנגשויות
        startCollisionThread();
    }

    private void spawnBags(int n) {
        for (int i = 0; i < n; i++) {
            GarbageBag b = new GarbageBag();
            garbageBags.add(b);
            add(b);
        }
        revalidate();
        repaint();
    }

    private void spawnPeople(int n) {
        Rectangle area = new Rectangle(0, 0, WIDTH, HEIGHT);
        for (int i = 0; i < n; i++) {
            Person p = new Person(area);
            people.add(p);
            add(p);
            p.setSpeed(1 + (i % 2)); // האטה
        }
        setComponentZOrder(truck, 0);
        revalidate();
        repaint();
    }

    private void startCollisionThread() {
        collisionThread = new Thread(() -> {
            try {
                final int frameMs = 16; // ~60fps
                while (running) {
                    Rectangle truckBounds = truck.getBounds();

                    // איסוף שקיות שנאספו
                    List<GarbageBag> toRemove = new ArrayList<>();
                    for (GarbageBag b : new ArrayList<>(garbageBags)) {
                        if (truckBounds.intersects(b.getBounds())) {
                            toRemove.add(b);
                        }
                    }

                    // זיהוי פגיעה באדם
                    Person hitPerson = null;
                    long now = System.currentTimeMillis();
                    if (now - lastHitAt >= HIT_COOLDOWN_MS) {
                        for (Person p : new ArrayList<>(people)) {
                            Rectangle pr = p.getBounds();
                            int cx = pr.x + pr.width / 2;
                            int cy = pr.y + pr.height / 2;
                            if (truckBounds.contains(cx, cy)) {
                                hitPerson = p;
                                break;
                            }
                        }
                    }

                    if (hitPerson != null) {
                        final Person victim = hitPerson;
                        lastHitAt = now;
                        SwingUtilities.invokeLater(() -> handlePersonHit(victim));
                    }

                    if (!toRemove.isEmpty()) {
                        SwingUtilities.invokeLater(() -> {
                            for (GarbageBag b : toRemove) {
                                remove(b);
                                garbageBags.remove(b);
                                score += 1;
                            }
                            scoreLabel.setText("Score: " + score);

                            if (garbageBags.isEmpty()) {
                                // קודם נצייר מחדש כדי שהשקית האחרונה תיעלם
                                revalidate();
                                repaint();

                                // השהייה קצרה לפני הצגת הודעת הניצחון
                                new javax.swing.Timer(150, e2 -> winGame()) {{
                                    setRepeats(false);
                                    start();
                                }};
                                return; // לא להמשיך אחרי ניצחון
                            }

                            revalidate();
                            repaint();
                        });
                    }

                    Thread.sleep(frameMs);
                }
            } catch (InterruptedException ignored) {}
        }, "CollisionChecker");
        collisionThread.setDaemon(true);
        collisionThread.start();
    }

    private void handlePersonHit(Person victim) {
        if (!running) return;

        if (victim != null) {
            remove(victim);
            people.remove(victim);
            victim.stop();
            revalidate();
            repaint();
        }

        lives = Math.max(0, lives - 1);
        updateLivesLabel();

        if (lives <= 0) {
            gameOver();
        }
    }

    private void updateLivesLabel() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lives; i++) sb.append("❤️");
        livesLabel.setText(sb.toString());
    }

    // === הודעת ניצחון ===
    private void winGame() {
        if (!running) return;
        running = false;

        truck.stop();
        for (Person p : people) p.stop();
        if (collisionThread != null) collisionThread.interrupt();

        int choice = JOptionPane.showOptionDialog(
                theBord,
                "🏆 ניצחת את המשחק! כל השקיות נאספו.\nScore: " + score + "\n\nהאם תרצה לשחק שוב?",
                "Victory",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new Object[]{"🎮 שחק שוב", "❌ יציאה"},
                "🎮 שחק שוב"
        );

        if (choice == JOptionPane.YES_OPTION) {
            restartGame();
        } else {
            SwingUtilities.invokeLater(() -> {
                theBord.getContentPane().removeAll();
                MainScene mainScene = new MainScene(theBord);
                theBord.add(mainScene);
                theBord.revalidate();
                theBord.repaint();
            });
        }
    }

    // === הודעת הפסד עם שלוש אפשרויות ===
    private void gameOver() {
        if (!running) return;
        running = false;

        truck.stop();
        for (Person p : people) p.stop();
        if (collisionThread != null) collisionThread.interrupt();

        int choice = JOptionPane.showOptionDialog(
                theBord,
                "💀 המשחק נגמר! 💀\nהניקוד שלך: " + score + "\n\nמה תרצה לעשות?",
                "Game Over",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new Object[]{"🎮 שחק שוב", "📘 הוראות", "🏠 לתפריט הראשי"},
                "🎮 שחק שוב"
        );

        if (choice == 0) {
            restartGame();
        } else if (choice == 1) {
            SwingUtilities.invokeLater(() -> {
                theBord.getContentPane().removeAll();
                Instructions instructions = new Instructions(theBord);
                theBord.add(instructions);
                theBord.revalidate();
                theBord.repaint();
            });
        } else {
            SwingUtilities.invokeLater(() -> {
                theBord.getContentPane().removeAll();
                MainScene mainScene = new MainScene(theBord);
                theBord.add(mainScene);
                theBord.revalidate();
                theBord.repaint();
            });
        }
    }

    // === התחלה מחדש של המשחק ===
    private void restartGame() {
        SwingUtilities.invokeLater(() -> {
            theBord.getContentPane().removeAll();
            StartGame newGame = new StartGame(theBord);
            theBord.add(newGame);
            theBord.revalidate();
            theBord.repaint();
        });
    }

    public void stopAll() {
        running = false;
        truck.stop();
        for (Person p : people) p.stop();
        if (collisionThread != null) collisionThread.interrupt();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImg != null) {
            g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
