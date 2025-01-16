package lab;

import java.util.Random;

public class Labyrinth {
    private char[][] grid;
    private int size;

    public Labyrinth(int size, double obstacleDensity) {
        this.size = size;
        this.grid = new char[size][size];
        generate(obstacleDensity);
    }

    private void generate(double obstacleDensity) {
        Random random = new Random();

        // Create walls and paths
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = random.nextDouble() < obstacleDensity ? '#' : '.';
            }
        }

        int x = size - 1, y = 0;
        while (x > 0 || y < size - 1) {
            grid[x][y] = '.';
            if (x > 0 && (y == size - 1 || random.nextBoolean())) {
                x--; 
            } else {
                y++; 
            }
        }
        grid[0][size - 1] = '.'; 
    }

    public char getCell(int x, int y) {
        return grid[x][y];
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < size && y >= 0 && y < size;
    }
}
