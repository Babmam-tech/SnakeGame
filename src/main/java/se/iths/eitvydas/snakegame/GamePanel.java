package se.iths.eitvydas.snakegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener {

    static final int CELL_SIZE = 25;
    static final int GRID_WIDTH = 20;
    static final int GRID_HEIGHT = 20;

    private List<Point> snake = new ArrayList<>();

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

        snake.add(new Point(10, 10));
        snake.add(new Point(9, 10));
        snake.add(new Point(8, 10));

        timer = new Timer(150, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.GREEN);
        for (Point p : snake) {
            g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
        g.setColor(Color.YELLOW);
        Point head = snake.get(0);
        g.fillRect(head.x * CELL_SIZE, head.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Point head = snake.get(0);
        Point newHead = new Point(head.x + dirX, head.y + dirY);

        snake.add(0, newHead);
        snake.remove(snake.size() - 1);

        repaint();
    }
}
