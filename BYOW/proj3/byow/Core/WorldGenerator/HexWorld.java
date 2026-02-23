package byow.Core.WorldGenerator;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import java.awt.*;
import java.util.Date;
import java.util.Random;

/**
 * Draws a world consisting of hexagonal regions.
 */
public class HexWorld {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 38;

    private static final long SEED = 2873123;
    private static final Random RANDOM = new Random(SEED);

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

    /** Private class representing the position of the hexagon */
    public static class Position {
        int x;
        int y;

        public Position(int x, int y) {
            this.x = x;
            this.y = y;
        }
        public static byow.Core.WorldGenerator.Position getRandomPosition(Random random, int xMax, int yMax, int xMin, int yMin, String type) {
            int randomWidth = random.nextInt(xMax - xMin) + xMin;
            int randomHeight = random.nextInt(yMax - yMin) + yMin;
            return new byow.Core.WorldGenerator.Position(randomWidth, randomHeight);
        }
        public Position updateLocation(int x, int y) {
            return new Position(this.x + x, this.y + y);
        }
    }


    /** Method that creates the single Hexagons */
    public static TETile[][] drawHexHelper(TETile[][] tiles, Position startPosition,
                                     int startingRowLength,
                                     int currentRowLength, TETile[][] original) {

        // Assigns the tile values to the tileMap -- Top and bottom positions
        tiles = createRowOfTiles(startPosition, tiles, currentRowLength, original);
        int hexMaxRowLength = ((startingRowLength - 1) * 2) + startingRowLength;

        // Recursively assign the rest of the tiles -- Top tiles only
        if (currentRowLength < hexMaxRowLength)
        {
            Position nextPosition = startPosition.updateLocation(-1, - 1);
            drawHexHelper(tiles, nextPosition, startingRowLength, currentRowLength + 2, original);
        }

        // Once recursive call stack works back, add the bottom tiles
        Position reflectedPosition = startPosition.updateLocation(0, currentRowLength - hexMaxRowLength - 1);
        return createRowOfTiles(reflectedPosition, tiles, currentRowLength, original);
    }

    /** Creates the world of hexagons */
    public TETile[][] createHexWorld(TETile[][] tiles, Position p, int size) {
        if (size < 2) {
            return tiles;
        }

        // Create a blank slate, fill it up with a hexagon of the original
        TETile[][] darkMap = new TETile[WIDTH][HEIGHT];
        fillWithBlankTiles(darkMap);
        tiles = drawHexHelper(darkMap, p, size, size, tiles);
        return tiles;
    }

    /** Helper method that creates the columns recursively of hexagons */
    public void hexColumnCreator(TETile[][] tiles, Position p, int size, int hexCount) {

        // Base case of recursion
        if (hexCount < 1) {
            return;
        }

        createHexWorld(tiles, p, size);

        if (hexCount > 1) {
            Position nextPosition = getBottomHexagon(p, size);
            hexColumnCreator(tiles, nextPosition, size, hexCount - 1);
        }

    }

    /** Returns the Position of the next Hexagon in the column */
    public Position getBottomHexagon(Position p, int size) {
        return p.updateLocation(0, size * -2);
    }

    /** Creates the tesslations of hexagons */
    public void tesslateHexagons(TETile[][] tiles, Position p,  int hexSize, int tessSize) {

        for (int i = 0; i < tessSize; i++) {
            p = getTopRightNeighbor(p, hexSize);
            hexColumnCreator(tiles, p, hexSize, tessSize + i);
        }

        for (int i = tessSize - 2; i >= 0; i -= 1) {
            p = getBottomRightNeighbor(p, hexSize);
            hexColumnCreator(tiles, p, hexSize, tessSize + i);
        }
    }


    /** Creates a row of tiles based on the input length */
    public static TETile[][] createRowOfTiles(Position p, TETile[][] tiles, int length, TETile[][] original) {
        for (int xShift = 0; xShift < length; xShift += 1) {
            tiles[Math.min(p.x + xShift, 79)][Math.min(p.y, 37)] =
                    original[Math.min(p.x + xShift, 79)][Math.min(p.y, 37)];

        }

        return tiles;
    }

    /** Returns the hexagon that is directly to the top right */
    public  Position getTopRightNeighbor(Position p, int size) {
        return p.updateLocation(2 * size - 1, size);
    }

    /** Returns the tesselation of the neighbor below the very top hexagon colum */
    public  Position getBottomRightNeighbor(Position p, int size) {
        return p.updateLocation(2 * size - 1, -size);
    }


    /** Picks a RANDOM tile with a 33% change of being
     *  a wall, 33% chance of being a flower, and 33%
     *  chance of being empty space.
     */
    public static TETile randomTile() {
        int tileNum = RANDOM.nextInt(5);
        switch (tileNum) {
            case 0: return Tileset.GRASS;
            case 1: return Tileset.FLOWER;
            case 2: return Tileset.SAND;
            case 3: return Tileset.MOUNTAIN;
            case 4: return Tileset.TREE;
            default: return Tileset.NOTHING;
        }
    }

    public void main(String[] args) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        TETile[][] world = new TETile[WIDTH][HEIGHT];
        fillWithBlankTiles(world);
        Random random = new Random(new Date().getTime()/1000);
        byow.Core.WorldGenerator.Position newPos = Position.getRandomPosition(random, 90, 90, 10, 10, "Hex");
        Position initialPosition = new Position(50, 30);
        createHexWorld(world, initialPosition, 5);
        // tesslateHexagons(world, initialPosition,4, 4);

        ter.renderFrame(world);
    }
}
