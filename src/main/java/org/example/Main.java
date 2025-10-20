package org.example;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            JFrame window = new JFrame("Garbage Game");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setSize(1200, 800);
            window.setLocationRelativeTo(null);
            window.setResizable(false);

            MainScene mainScene = new MainScene(window);
            window.setContentPane(mainScene);
            window.setVisible(true);
        });
    }
}
