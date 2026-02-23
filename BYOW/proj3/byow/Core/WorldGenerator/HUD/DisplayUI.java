package byow.Core.WorldGenerator.HUD;

import byow.TileEngine.TETile;
import edu.princeton.cs.introcs.StdDraw;

import java.awt.*;


public class DisplayUI {

    private String userSelectedTile;

    public DisplayUI(String startTileDescription) {
        setUserSelectedTile(startTileDescription);
    }

    public void setUserSelectedTile(String tileDescription) {
        this.userSelectedTile = tileDescription;
    }

    /** Sets the tile description into the tilemap
     * -- NOTE: The tile description is added to a large empty string to prevent words
     * -- from overwriting other words
     */
    public TETile[][] displayUserHUD(TETile[][] tiles, int x, int y) {
        String tileDescription = tiles[Math.min((int) StdDraw.mouseX(),79)][Math.min((int) StdDraw.mouseY(), 34)].description();
        tiles = setSelectedTile(tiles, x, y, tileDescription);
        return tiles;
    }

    /** Method updates the tile description in top left corner of HUD, ONLY if it changed */
    public TETile[][] setSelectedTile(TETile[][] tiles, int x, int y, String description) {

        // Only change the tilemap if the tile description is different
        if (!userSelectedTile.equals(description)) {
            userSelectedTile = description;
            // Add big blank so when rewriting the description, letters of previous longer words do not show
            description += "                                ";
            tiles = insertWordTiles(description, tiles, x, y);
        }

        return tiles;
    }


    /** Method that inserts the tile description into tile map
     * -- The highest y room position is 33, so at 36, the words will not be overwritten
     */
    public TETile[][] insertWordTiles(String description, TETile[][] tiles, int x, int y) {
        // Set the x and y to values that can not have rooms place there
        for (int index = 0; index < description.length(); index++) {
            StdDraw.setPenRadius(10);
            TETile character = new TETile(description.charAt(index), Color.white, Color.black, "Letters");
            tiles[x + index][y] = character;
        }

        return tiles;
    }

}
