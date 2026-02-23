package byow.lab12;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import java.util.Random;
import java.lang.*;

public class SquareWorld {
    private static final int WIDTH = 50;
    private static final int HEIGHT = 50;

    private static final long SEED = 12934;
    private static final Random RANDOM = new Random(SEED);
    private static final int minimumHeight = 5;

    /**
     * Fills the given 2D array of tiles with RANDOM tiles.
     * @param tiles
     */
    public static void fillWithBlankTiles(TETile[][] tiles) {
        int height = tiles[0].length;
        int width = tiles.length;
        for (int x = 0; x < width; x += 1) {
            for (int y = 0; y < height; y += 1) {
                tiles[x][y] = Tileset.NOTHING;
            }
        }
    }



    /** Primary method to generate a rectangular, calls helper methods for size */
    public static void generatingRandomRoom(TETile[][] tiles, Position anchor, int numberOfRooms) {

        generateRoomLength(tiles, anchor);
        Position nextPosition = anchor.updateLocation();

        // Recursive call base case
        if (numberOfRooms == 0) {
            System.out.println(nextPosition.y);
            return;
        }
        generatingRandomRoom(tiles, nextPosition, numberOfRooms - 1);
    }

    /** Generates the sides of the room being generated */
    private static void generateRoomLength(TETile[][] tiles, Position roomPosition) {
        for (int y = minimumHeight; y < roomPosition.y; y++) {
            if (y < HEIGHT) {
                tiles[roomPosition.x][y] = Tileset.WALL;
            }
        }
    }



    /** Generates a room, randomly between cookie cutter room size options */
    public static int randomRoomDimension(int currentCoordinate) {
        int randomCoordinate = RANDOM.nextInt(15) + currentCoordinate;
        if (randomCoordinate < 50) {
            return randomCoordinate;
        } else {
            return randomCoordinate - currentCoordinate;
        }
    }

    /** Private class representing the position of the hexagon */
    private static class Position {
        int x;
        int y;

        Position(int x, int y) {
            this.x = x;
            this.y = y;
        }

        /** Updates the current location of the tile object in question */
        public Position updateLocation() {
            return new Position(randomRoomDimension(this.x), randomRoomDimension(this.y));
        }

    }

    public static void main(String[] args) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        TETile[][] randomTiles = new TETile[WIDTH][HEIGHT];
        fillWithBlankTiles(randomTiles);
        Position initialPosition = new Position(5, 5);
        generatingRandomRoom(randomTiles, initialPosition, 5);
        ter.renderFrame(randomTiles);
    }

}
