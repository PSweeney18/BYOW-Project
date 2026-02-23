package byow.Core.WorldGenerator.PreviousSave;

import byow.Core.WorldGenerator.Position;
import byow.TileEngine.TETile;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class GameSave {

    /** Constructor saves the state of the game, the world light mode setting, as well as the user's start position */
    public GameSave() {

    }



    /** Method used to save the game for InteractWithKeyboard method */
    public void saveKeyboardWorld(TETile[][] startWorld, TETile[][] finalWorldFrame, boolean nightMode, Position endPosition) {
        saveBaseWorldObjects(finalWorldFrame, nightMode, endPosition);
        saveGameHelper("OriginalStateSave.txt", startWorld);
    }

    /** Method used to save the game for objects used in Engine.InteractWithInputString
     * -- AND the keyboard world */
    public void saveBaseWorldObjects(TETile[][] finalWorldFrame, boolean nightMode, Position finalPos) {
        saveGameHelper("FinalStateSave.txt", finalWorldFrame);
        saveGameHelper("NightMode.txt", nightMode);
        saveGameHelper("PlayerStart.txt", finalPos);
    }

    /** Helper method to simplify code for game saving
     * -- Saves each object as a file with the given name
     */
    public void saveGameHelper(String fileName, Object object) {
        // Saves the whatever name of the object to a particular folder in the project
        fileName = "byow/Core/WorldGenerator/PreviousSave/" + fileName;
        try {
            FileOutputStream fos = new FileOutputStream(fileName);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(object);
            oos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
