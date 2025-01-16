package lab;

import java.util.Random;

public class Dragon extends Character {
    private Labyrinth labyrinth;
    private Random random;

    public Dragon(Labyrinth labyrinth, int size) {
        super(0, 0);
        this.labyrinth = labyrinth;
        this.random = new Random();
        spawn(size);
    }

    private void spawn(int size) {
        do {
            x = random.nextInt(size);
            y = random.nextInt(size);
        } while (labyrinth.getCell(x, y) == '#' || (x == size - 1 && y == 0));
    }

    @Override
    public void move() {
        int direction = random.nextInt(4);
        int nextX = x, nextY = y;

        switch (direction) {
            case 0: nextX--; break; 
            case 1: nextX++; break; 
            case 2: nextY--; break; 
            case 3: nextY++; break; 
        }

        if (labyrinth.isInBounds(nextX, nextY) && labyrinth.getCell(nextX, nextY) != '#') {
            setPosition(nextX, nextY);
        }
    }
}
