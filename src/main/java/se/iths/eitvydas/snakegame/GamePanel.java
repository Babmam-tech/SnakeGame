package se.iths.eitvydas.snakegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GamePanel extends JPanel implements ActionListener {

    static final int CELL_SIZE = 25;
    static final int GRID_WIDTH = 20;
    static final int GRID_HEIGHT = 20;

    private int headX = 10;
    private int headY = 10;

    private Timer timer;

    private int dirX = 1;
    private int dirY = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(CELL_SIZE * GRID_WIDTH, CELL_SIZE * GRID_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    dirX = 1;
                    dirY = 0;
                } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    dirX = -1;
                    dirY = 0;
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    dirX = 0;
                    dirY = -1;
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    dirX = 0;
                    dirY = 1;
                }
            }
        });
        timer = new Timer(150, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.GREEN);
        g.fillRect(headX * CELL_SIZE, headY * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        headX += dirX;
        headY += dirY;
        repaint();
    }
}
