package se.iths.eitvydas.snakegame;
import javax.swing.*;

public class Main {

    public static void main (String[] args) {
        JFrame frame = new JFrame("Snake");
        frame.add(new GamePanel());
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
