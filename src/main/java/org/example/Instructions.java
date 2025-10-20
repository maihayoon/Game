package org.example;

import javax.swing.*;
import java.awt.*;

public class Instructions extends JPanel {
    private Image background;
    private JFrame window;
    public static final int WIDTH_BUTTON = 245;
    public static final int HEIGHT_BUTTON = 80;
    public Instructions(JFrame window) {
        this.window = window;

        background = new ImageIcon(getClass().getResource("/instructions.png")).getImage();
        this.setLayout(null);
        this.setBounds(0, 0, 1200, 800);

        JButton backButton = new JButton("Back");
        backButton.setBounds(50, 700, 100, 40);
        add(backButton);

        backButton.addActionListener(e -> {
            window.getContentPane().removeAll();
            MainScene mainScene = new MainScene(window);
            window.add(mainScene);
            window.revalidate();
            window.repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
       g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    }
}
