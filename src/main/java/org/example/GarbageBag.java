package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class GarbageBag extends JPanel {
    public final int WIDHTSIZE = 50;
    public final int HEIGHTSIZE = 50;
    private int y;
    private int x;

    private final Image image;

    public GarbageBag() {
        Random random = new Random() ;
        this.x = random.nextInt(40,1120);
        this.y = random.nextInt(40,720);

        image = new ImageIcon(getClass().getResource("/bag.png")).getImage();
        setLayout(null);
        setOpaque(false);
        setBounds(x, y, WIDHTSIZE, HEIGHTSIZE);

    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }
}
