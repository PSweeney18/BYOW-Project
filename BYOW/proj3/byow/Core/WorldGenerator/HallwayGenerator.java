package byow.Core.WorldGenerator;


import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

public class HallwayGenerator {

        // (X,Y) Position that corresponds to the previous room
        private Position beginningRoomPosition;


        public TETile[][] createHallway(TETile[][] tiles, Position startPos, Position endPosition) {
            // The start and end position have one of the same axis values
            beginningRoomPosition = startPos;

            if (startPos.y == endPosition.y) {
                tiles = createHorizontalHallway(tiles, startPos, endPosition);
            } else {
                tiles = createVerticalHallway(tiles, startPos, endPosition);
            }

            return tiles;

        }

        public TETile[][] createVerticalHallway(TETile[][] tiles, Position start, Position end) {
            int startingYIndex = getStartingIndex(true, end);
            int endingIndex = getEndingIndex(true, end);


            // Start at startingYindex + 1 to make sure endpoints are properly walled off
            for (int y = startingYIndex; y < endingIndex + 1; y += 1) {
                tiles = encloseHallway(tiles, start.x + 1, y);
                tiles = encloseHallway(tiles, start.x - 1,y);
                tiles[beginningRoomPosition.x][y] = Tileset.FLOOR;
            }

            return tiles;
        }


        public TETile[][] createHorizontalHallway(TETile[][] tiles, Position start, Position end) {
            int startingXIndex = getStartingIndex(false, end);
            int endingIndex = getEndingIndex(false, end);

            // Start at startingXindex + 1 to make sure endpoints are properly walled off
            for (int x = startingXIndex; x < endingIndex + 1; x += 1) {
                tiles = encloseHallway(tiles, x,start.y + 1);
                tiles = encloseHallway(tiles, x,start.y - 1);
                tiles[x][beginningRoomPosition.y] = Tileset.FLOOR;
            }

            return tiles;
        }

        /** Helper method that creates walls only over BLANK tiles, NOT FLOOR TILES */
        public TETile[][] encloseHallway(TETile[][] tiles, int x, int y) {

            // If tile is a blank, put a wall there
            if (tiles[x][y] == Tileset.NOTHING) {
                tiles[x][y] = Tileset.WALL;
            }

            return tiles;
        }



        // Returns the MINIMUM starting position depending on the direction of the hallway
        public int getStartingIndex(boolean isHallwayVertical, Position hallwayLocation) {
            if (isHallwayVertical) {
                return Math.min(beginningRoomPosition.y, hallwayLocation.y);
            } else {
                return Math.min(beginningRoomPosition.x, hallwayLocation.x);
            }
        }

        // Returns the MAXIMUM starting position depending on the direction of the hallway
        public int getEndingIndex(boolean isHallwayVertical, Position hallwayLocation) {
            if (isHallwayVertical) {
                return Math.max(beginningRoomPosition.y, hallwayLocation.y);
            } else {
                return Math.max(beginningRoomPosition.x, hallwayLocation.x);
            }
        }


    /** Method creates hallway for all the binary space partitioning tree sister leaf nodes */
    public TETile[][] connectSisterLeafRooms(Position[] dimensions, Position[] startPoints, TETile[][] tiles) {
        int counter = 0;
        HallwayGenerator hallway = new HallwayGenerator();

        while (counter < dimensions.length - 1) {
            Position start = new Position(
                    startPoints[counter].x + (dimensions[counter].x / 2),
                    startPoints[counter].y + (dimensions[counter].y / 2));
            Position end = new Position(
                    startPoints[counter + 1].x + (dimensions[counter + 1].x / 2),
                    startPoints[counter + 1].y + (dimensions[counter + 1].y / 2));
            tiles = generateHallway(tiles, start, end, hallway);
            counter += 1;
        }

        return tiles;
    }

    /** Helper method that generates a hallway for every single sister leaf node
     * -- NOTE: if both the X AND Y are different, then two hallways must be generated (vertical + horizontal)
     */
    public TETile[][] generateHallway(TETile[][] tiles, Position start,
                                      Position end,
                                      HallwayGenerator hallway) {

        // Generates first hallway for all sister leaf nodes
        tiles = hallway.createHallway(tiles, start, end);

        // Generates a second hallway to account for the difference in both parameters
        // i.e. if room 1 was in top left and room 2 in bottom right, we need a vertical and horizontal hallway
        if (start.x != end.x && start.y != end.y) {
            tiles = hallway.createHallway(tiles, new Position(start.x, end.y), end);
        }

        return tiles;
    }

}
