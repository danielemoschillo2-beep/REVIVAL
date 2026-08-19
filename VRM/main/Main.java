package VRM.main;

import javax.swing.JFrame;

public class Main {

    public static void main(String[] args) {

        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(true);
        window.setTitle("Revival");

        GamePanel gamePanel = new GamePanel();
        FullscreenManager fullscreenManager = new FullscreenManager(window, gamePanel);
        gamePanel.setFullscreenManager(fullscreenManager);
        window.add(gamePanel);

        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);

        gamePanel.setupGame();
        gamePanel.startGameThread();

    }

}
