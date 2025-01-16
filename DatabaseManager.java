package lab;
import javax.swing.JFrame;
import java.sql.*;
import javax.swing.*; 
import java.awt.*;   
import java.awt.event.*; 

public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/labyrinth_game";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "bta5bp";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to connect to the database.");
        }
    }

    public void saveHighScore(String playerName, int score) {
        String sql = "INSERT INTO highscores (player_name, score) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, playerName);
            stmt.setInt(2, score);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    
    public void displayHighScores() {
    String sql = "SELECT player_name, score FROM highscores ORDER BY score DESC LIMIT 10";

    String[][] data = new String[10][2];
    String[] columnNames = {"Player Name", "Score"};
    
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        int row = 0;
        while (rs.next() && row < 10) {
            data[row][0] = rs.getString("player_name");
            data[row][1] = String.valueOf(rs.getInt("score"));
            row++;
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Error fetching high scores", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }


    JTable table = new JTable(data, columnNames);
    table.setEnabled(false); 
    table.setFillsViewportHeight(true);

  
    JScrollPane scrollPane = new JScrollPane(table);


    JFrame highScoresFrame = new JFrame("Top 10 High Scores");
    highScoresFrame.setSize(400, 300);
    highScoresFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    highScoresFrame.add(scrollPane); 
    highScoresFrame.setVisible(true);
}

}