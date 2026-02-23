package byow.Core.WorldGenerator;

import java.io.Serializable;
import java.util.Random;

public class Position implements Serializable {
    int x;
    int y;

    // String helps differentiate between a room dimension, room start point and a hallway start point
    String direction;
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }


    public void setDirection(String sliceDirection) {
        this.direction = sliceDirection;
    }

    /** Helper method that generates a pseudo random room Position */
    public static Position getRandomPosition(Random random, int xMax, int yMax, int xMin, int yMin, String type) {
        int randomWidth = random.nextInt(Math.max(Math.abs(xMax - xMin), 1)) + xMin;
        int randomHeight = random.nextInt(Math.max(Math.abs(yMax - yMin), 1)) + yMin;
        Position newPos = new Position(randomWidth, randomHeight);
        newPos.setDirection(type);
        return newPos;
    }

}
