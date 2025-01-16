package lab;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class Lab extends JFrame {

    private static final int GRID_SIZE = 10;
    private static final int CELL_SIZE = 50;
    private int winCount; 



    private Labyrinth labyrinth;
    private Player player;
    private Dragon dragon;
    private boolean gameRunning;
    private boolean isPaused;
    private int score;
    private double difficulty;
    private long startTime;

    private Image wallImage;
    private Image playerImage;
    private Image dragonImage;
    private Image backgroundImage;

    public Lab() {
        labyrinth = new Labyrinth(GRID_SIZE, 0.2);
        player = new Player(GRID_SIZE - 1, 0);
        dragon = new Dragon(labyrinth, GRID_SIZE);
        gameRunning = true;
        isPaused = false;
        score = 0;
        difficulty = 0.2;
        winCount = 0;


        loadImages();

        setTitle("Labyrinth Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(GRID_SIZE * CELL_SIZE + 16, GRID_SIZE * CELL_SIZE + 39);

        GamePanel gamePanel = new GamePanel();
        add(gamePanel);

        setupMenu();
        setupKeyListener(gamePanel);

        startTimer();

        setVisible(true);
    }

    private void setupMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");

        JMenuItem restartItem = new JMenuItem("Restart");
        restartItem.addActionListener(e -> restartGame());
        gameMenu.add(restartItem);

        JMenuItem pauseItem = new JMenuItem("Pause/Resume");
        pauseItem.addActionListener(e -> togglePause());
        gameMenu.add(pauseItem);

        JMenuItem highScoreItem = new JMenuItem("View High Scores");
        highScoreItem.addActionListener(e -> displayHighScores());
        gameMenu.add(highScoreItem);

        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    private void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            JOptionPane.showMessageDialog(this, "Game Paused", "Pause", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void setupKeyListener(JPanel gamePanel) {
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();
        gamePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameRunning && !isPaused) {
                    handlePlayerInput(e.getKeyCode());
                    gamePanel.repaint();
                }
            }
        });

        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (gameRunning && !isPaused) {
                    dragon.move();
                    checkGameOver();
                    gamePanel.repaint();
                }
            }
        }, 500, 500);
    }

    private void loadImages() {
        wallImage = new ImageIcon(getClass().getResource("/data/wall.jpg")).getImage();
        playerImage = new ImageIcon(getClass().getResource("/data/boy.png")).getImage();
        dragonImage = new ImageIcon(getClass().getResource("/data/dr.png")).getImage();
        backgroundImage = new ImageIcon(getClass().getResource("/data/background.jpg")).getImage();
    }

    private void handlePlayerInput(int keyCode) {
        int nextX = player.getX();
        int nextY = player.getY();

        switch (keyCode) {
            case KeyEvent.VK_W: case KeyEvent.VK_UP:    nextX--; break; // Up
            case KeyEvent.VK_S: case KeyEvent.VK_DOWN:  nextX++; break; // Down
            case KeyEvent.VK_A: case KeyEvent.VK_LEFT:  nextY--; break; // Left
            case KeyEvent.VK_D: case KeyEvent.VK_RIGHT: nextY++; break; // Right
        }

        player.move(nextX, nextY, labyrinth);
        checkGameOver();
    }

    private void checkGameOver() {
    if (Math.abs(player.getX() - dragon.getX()) <= 1 && Math.abs(player.getY() - dragon.getY()) <= 1) {
        gameRunning = false;
        stopTimer();

        String playerName = JOptionPane.showInputDialog(this, "Enter your name:", "Game Over", JOptionPane.PLAIN_MESSAGE);
        if (playerName != null && !playerName.trim().isEmpty()) {
            DatabaseManager dbManager = new DatabaseManager();
            dbManager.saveHighScore(playerName, score);
        }

        JOptionPane.showMessageDialog(this, "Game Over! The dragon got you.", "Game Over", JOptionPane.ERROR_MESSAGE);
        resetGame();
    } 
    else if (player.getX() == 0 && player.getY() == GRID_SIZE - 1) {
        winCount++;
        score++;
        stopTimer();

        if (winCount == 10) {
            gameRunning = false;
            JOptionPane.showMessageDialog(this, "Congratulations! You have won the game by escaping 10 times without getting caught!", "Victory", JOptionPane.INFORMATION_MESSAGE);
            resetGame();
        } else {
            increaseDifficulty();
            restartGame();
        }
    }
}


    private void increaseDifficulty() {
        difficulty = Math.min(0.5, difficulty + 0.05);
    }

    private void restartGame() {
        labyrinth = new Labyrinth(GRID_SIZE, difficulty);
        player = new Player(GRID_SIZE - 1, 0);
        dragon = new Dragon(labyrinth, GRID_SIZE);
        gameRunning = true;
        isPaused = false;
        startTimer();
    }

   private void resetGame() {
    difficulty = 0.2;
    score = 0;
    winCount = 0;
    restartGame();
}


    private void startTimer() {
        startTime = System.currentTimeMillis();
    }

    private void stopTimer() {
        long elapsedTime = System.currentTimeMillis() - startTime;
        System.out.println("Time elapsed: " + (elapsedTime / 1000.0) + " seconds.");
    }

    private void displayHighScores() {
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.displayHighScores();
    }

    private class GamePanel extends JPanel {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

        int visibilityRadius = 3;

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (Math.abs(player.getX() - i) <= visibilityRadius && Math.abs(player.getY() - j) <= visibilityRadius) {
                    if (labyrinth.getCell(i, j) == '#') {
                        g2d.drawImage(wallImage, j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
                    } else {
                        g2d.setColor(Color.LIGHT_GRAY);
                        g2d.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    }
                    g2d.setColor(Color.GRAY);
                    g2d.drawRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);

                    if (dragon.getX() == i && dragon.getY() == j) {
                        g2d.drawImage(dragonImage, dragon.getY() * CELL_SIZE, dragon.getX() * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
                    }
                } else {
                  
                    g2d.setColor(Color.BLACK);
                    g2d.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        g2d.drawImage(playerImage, player.getY() * CELL_SIZE, player.getX() * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
    }
}


    public static void main(String[] args) {
        SwingUtilities.invokeLater(Lab::new);
    }
}
