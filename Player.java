package lab;

public class Player extends Character {

    public Player(int x, int y) {
        super(x, y);
    }

    public void move(int nextX, int nextY, Labyrinth labyrinth) {
        if (labyrinth.isInBounds(nextX, nextY) && labyrinth.getCell(nextX, nextY) != '#') {
            setPosition(nextX, nextY);
        }
    }

    @Override
    public void move() {
       
    }
}
