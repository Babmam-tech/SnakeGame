package se.iths.eitvydas.snakegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    static final int CELL_SIZE = 25;
    static final int GRID_WIDTH = 20;
    static final int GRID_HEIGHT = 20;

    private Point food;

    private Random random = new Random();

    private List<Point> snake = new ArrayList<>();

    private boolean gameOver = false;

    private int score = 0;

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
                if (e.getKeyCode() == KeyEvent.VK_RIGHT && dirX != -1) {
                    dirX = 1;
                    dirY = 0;
                } else if (e.getKeyCode() == KeyEvent.VK_LEFT && dirX != 1) {
                    dirX = -1;
                    dirY = 0;
                } else if (e.getKeyCode() == KeyEvent.VK_UP && dirY != 1) {
                    dirX = 0;
                    dirY = -1;
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN && dirY != -1) {
                    dirX = 0;
                    dirY = 1;
                }
            }
        });

        snake.add(new Point(10, 10));
        snake.add(new Point(9, 10));
        snake.add(new Point(8, 10));

        placeFood();

        timer = new Timer(150, this);
        timer.start();
    }

    private void placeFood() {
        do {
            int x = random.nextInt(GRID_WIDTH);
            int y = random.nextInt(GRID_HEIGHT);
            food = new Point(x, y);
        } while (snake.contains(food));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.RED);
        g.fillRect(food.x * CELL_SIZE, food.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);

        g.setColor(Color.GREEN);
        for (Point p : snake) {
            g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
        g.setColor(Color.YELLOW);
        Point head = snake.get(0);
        g.fillRect(head.x * CELL_SIZE, head.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);

        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 20);
        g.setFont(new Font("Arial", Font.BOLD, 16));


        if (gameOver) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("Game Over", 140, 250);
        }

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Point head = snake.get(0);
        Point newHead = new Point(head.x + dirX, head.y + dirY);

        if (newHead.x < 0 || newHead.x >= GRID_WIDTH || newHead.y < 0 || newHead.y >= GRID_HEIGHT) {
            gameOver = true;
        }

        if (snake.contains(newHead)) {
            gameOver = true;
        }

        if (gameOver) {
            timer.stop();
            repaint();
            return;
        }

        snake.add(0, newHead);

        if (newHead.equals(food)) {
            placeFood();
            score++;
        } else {
            snake.remove(snake.size() - 1);
        }

        repaint();
    }
}
