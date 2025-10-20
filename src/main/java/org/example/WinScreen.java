package org.example;

import javax.swing.*;
import java.awt.*;

/**
 * מסך ניצחון שמופיע כאשר השחקן סיים לאסוף את כל השקיות.
 * כולל הודעת ניצחון וכפתור חזרה למסך הראשי.
 */
public class WinScreen extends JPanel {

    private final JFrame window;

    public WinScreen(JFrame window) {
        this.window = window;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245)); // רקע בהיר ונעים לעין

        // תווית עם הודעת הניצחון
        JLabel winLabel = new JLabel("🎉 ניצחת! כל השקיות נאספו!", SwingConstants.CENTER);
        winLabel.setFont(new Font("Arial", Font.BOLD, 28));
        winLabel.setForeground(new Color(30, 100, 30));

        // כפתור חזרה למסך הראשי
        JButton backButton = new JButton("חזרה למסך הראשי");
        backButton.setFont(new Font("Arial", Font.PLAIN, 20));
        backButton.setFocusPainted(false);
        backButton.setBackground(new Color(173, 216, 230)); // תכלת
        backButton.setForeground(Color.BLACK);
        backButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // פעולה בלחיצה על הכפתור
        backButton.addActionListener(e -> {
            window.getContentPane().removeAll();
            MainScene mainScene = new MainScene(window);
            window.add(mainScene);
            window.revalidate();
            window.repaint();
        });

        // עיצוב סופי של הרכיבים
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.add(backButton);

        add(winLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}
