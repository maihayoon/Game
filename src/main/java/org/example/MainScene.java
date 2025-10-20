package org.example;

import javax.swing.*;
import java.awt.*;

public class MainScene extends JPanel {
    public static final int HEIGHT = 800;
    public static final int WIDTH = 1200;
    public static final int WIDTH_BUTTON = 245;
    public static final int HEIGHT_BUTTON = 80;
    public static final int X_BUTTON = 140;

    private Image backgroundImage;
    private JFrame window;

    public MainScene(JFrame window) {
        this.window = window;
        setLayout(null);
        setBounds(0, 0, WIDTH, HEIGHT);

        // רקע גרפי
        backgroundImage = new ImageIcon(getClass().getResource("/MainScene.png")).getImage();

        // מפעיל את המוזיקה הגלובלית (אם עדיין לא פועלת)
        BackgroundSound bgSound = new BackgroundSound("aspose_8_Bit_Go!_Action_Video_Game_Rock_Music_by_HeatleyB.wav");
        bgSound.playLoop();

        JButton button1 = new JButton();
        button1.setBounds(X_BUTTON, 510, WIDTH_BUTTON, HEIGHT_BUTTON);
        makeButtonInvisible(button1);
        add(button1);

        JButton button2 = new JButton();
        button2.setBounds(X_BUTTON, 620, WIDTH_BUTTON, HEIGHT_BUTTON);
        makeButtonInvisible(button2);
        add(button2);

        button1.addActionListener(e -> {
            window.getContentPane().removeAll();
            StartGame startGame = new StartGame(window);
            window.add(startGame);
            window.revalidate();
            window.repaint();
        });

        button2.addActionListener(e -> {
            window.getContentPane().removeAll();
            Instructions instructions = new Instructions(window);
            window.add(instructions);
            window.revalidate();
            window.repaint();
        });
    }

    private void makeButtonInvisible(JButton button) {
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }
}
