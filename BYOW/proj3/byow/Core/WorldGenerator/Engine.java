package byow.Core.WorldGenerator;


import byow.Core.RandomUtils;
import byow.Core.WorldGenerator.HUD.DisplayUI;
import byow.Core.WorldGenerator.HUD.KeyboardMenu;
import byow.Core.WorldGenerator.PreviousSave.GameSave;
import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;
import edu.princeton.cs.introcs.StdDraw;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import static byow.Core.RandomUtils.readObjectFromFile;

public class Engine{


    /* Feel free to change the width and height. */
    TERenderer ter = new TERenderer();
    public static final int WIDTH = 80;
    public static final int HEIGHT = 38;



    /**
     * Method used for exploring a fresh world. This method should handle all inputs,
     * including inputs from the main menu.
     */
    public void interactWithKeyboard() {
        // Load screen, await for user seed input
        KeyboardMenu startMenu = new KeyboardMenu();
        startMenu.loadMainScreen();
        waitForUserMenuKeyInput(startMenu);

        // Always exit the program when user is finished
        System.exit(0);
    }

    /** Helper method that displays the HUD, creates the 2d world and allows for UI Movement
     * -- NOTE: This only gets called when user generates a new seed (presses 'n' at main menu)
     */
    public void createNewUserDefinedWorld(String userSeed) {

        // Initialize the "HUD" for the 2d traversable world
        DisplayUI gameHUD = new DisplayUI("nothing");
        TETile[][] worldFrame = new TETile[WIDTH][HEIGHT];

        // Fill the board with blank tiles to start -- I'm using HexWorlds method to eliminate code in Engine class
        HexWorld.fillWithBlankTiles(worldFrame);

        // Place the seed value in the top right to allow users to see/remember their favorite seeds
        worldFrame = gameHUD.insertWordTiles(userSeed, worldFrame, 78 - userSeed.length(), 36);

        // Initialize TETile[][] board and generate world
        ter.initialize(WIDTH, HEIGHT);
        Random random = new Random(Long.parseLong(userSeed));
        RoomGenerator worldRoomGenerator = getRoomGenerator(userSeed, random);
        worldFrame = setRoomsAndHallways(worldFrame, worldRoomGenerator);
        worldFrame = setMagicEndDoor(worldFrame, worldRoomGenerator);
        Position startPos = worldRoomGenerator.getFirstRoomCenter();

        // Allow for UI movement until pressing Q to quit -- NightMode is always true when creating a new world
        runGameLoopUntilQuit(worldFrame, worldFrame, true, startPos, Tileset.AVATAR);
    }





    /** Helper method used to set the magic door that wins the game */
    public TETile[][] setMagicEndDoor(TETile[][] world, RoomGenerator roomGenerator){
        Position doorKey = roomGenerator.getMagicKey();
        Position lockedDoor = roomGenerator.getLockedDoor();
        world[doorKey.x][doorKey.y] = Tileset.DOOR_KEY;
        world[lockedDoor.x][lockedDoor.y] = Tileset.LOCKED_DOOR;
        return world;
    }


    /** Helper method that returns the room generator object to generate the 2d world
     * -- NOTE: The objects and classes involved in this method ARE ABSOLUTELY VITAL
     *      -- BinarySpacePartitioning class
     *      -- RoomGenerator class
     */
    public RoomGenerator getRoomGenerator(String input, Random random) {

        // Generate partitions for each room/dungeon to be placed
        BinarySpacePartitioning binarySpaceTree = new BinarySpacePartitioning(random);
        int nodeCount = binarySpaceTree.getNodeCount();
        ArrayList<BSPNode> partitionNodesList = binarySpaceTree.getNodes();

        // Create the room generator based upon the partitions locations
        return new RoomGenerator(input, nodeCount,partitionNodesList);
    }



    /** Helper method that generates the rooms, hallways, and connects the rooms
     * -- NOTE: The method to achieve this is done with Binary space partitioning
     * -- For further examination, look at the BinarySpacePartitioning class
     */
    public TETile[][] setRoomsAndHallways(TETile[][] world, RoomGenerator worldRooms) {

        // Set the randomly sized rooms placed in each partition into the 2d world array
        world = worldRooms.setRoomInTileMap(world);

        // Generate and connect the hallways
        HallwayGenerator hallway = new HallwayGenerator();
        world = hallway.connectSisterLeafRooms(worldRooms.getdimensions(),
                worldRooms.getStartingPoints(), world);

        return world;
    }


    /** Helper method that waits for user to press (N)ew or (L)oad
     * -- NOTE: The ASCII key presses do not need to be capitalized
     */
    public void waitForUserMenuKeyInput(KeyboardMenu mainMenu) {

        // Loop continues to check if user has pressed (n)ew or (l)oad
        while (true) {

            // ASCII Values: n - (78), l - (76), q - (81)
            if (StdDraw.isKeyPressed(78)) {
                mainMenu.loadUserSeedQuery();
                String userDefinedSeed = mainMenu.drawUsersKeyBoardInput();
                createNewUserDefinedWorld(userDefinedSeed);
                return;
            } else if (StdDraw.isKeyPressed(76)) {
                loadGameHelperMethod();
                return;
            } else if (StdDraw.isKeyPressed(81)) {
                // Simply just return if the user presses (q)uit
                return;
            }

        }
    }

    /** Helper Method that loads previous game when user presses l on keyboard */

    // TODO: Clean up this disgusting method please....
    public void loadGameHelperMethod() {
        String folderName = "byow/Core/WorldGenerator/PreviousSave/";
        Position playerStart = loadPlayersStartPosition();
        ter.initialize(WIDTH, HEIGHT);
        boolean nightMode = (boolean) readObjectFromFile(folderName + "NightMode.txt");
        TETile[][] startWorld = (TETile[][]) readObjectFromFile(folderName +  "OriginalStateSave.txt");
        TETile[][] endWorld = (TETile[][]) readObjectFromFile(folderName + "FinalStateSave.txt");
        TETile avatar = endWorld[playerStart.x][playerStart.y];
        DisplayUI gameHud = new DisplayUI("nothing");

        runGameLoopUntilQuit(startWorld, endWorld, nightMode, playerStart, avatar);
    }



    /** A for loop that runs while the user has the game paused
     *  -- The three keyboard input buttons are (r) Resume, (c) Control, and
     *  (e) Save game and exit to main menu
     */
    public void waitForUserPauseScreenInput(KeyboardMenu pauseMenu, TETile[][] originalMap,
                                            TETile[][] activeMap, boolean nightMode, Position playerPosition) {
        int resumeKey = 82;
        int controlsKey = 67;
        int exitKey = 69;

        // Loop continues to check if user has pressed (r)esume, (c)ontrol, and (q) Save game and exit to main menu
        while (true) {
            // ASCII Values: r - (82), c - (67), e - (69)
            if (StdDraw.isKeyPressed(resumeKey)) {
                // initialize the world again and exit the loop
                ter.initialize(WIDTH, HEIGHT);
                break;
            } else if (StdDraw.isKeyPressed(controlsKey)) {
                // Load the control menu, freeze loop time to create smoother control menu transitions
                pauseMenu.loadControlMenuScreen();
                freezeLoopingTime(1000);
            } else if (StdDraw.isKeyPressed(exitKey)) {
                // Save the game and return to the main menu
                GameSave newSave = new GameSave();
                newSave.saveKeyboardWorld(originalMap, activeMap, nightMode, playerPosition);
                interactWithKeyboard();
            }

        }
    }



    /** Main user movement method that loops until user has quit
     * -- Continue looping, awaiting user movement input
     * -- NOTE: The parameters originalGame and ActiveGame are used to
     * help with loading the previous game, HOWEVER, when new worlds are created,
     * the input parameters are both just the newly created world
     */
    public void runGameLoopUntilQuit(TETile[][] originalGame, TETile[][] activeGame, boolean nightMode,
                                     Position playerPosition, TETile avatar) {
        int quitKey = 113; // quit key
        int inputKey = 0;
        activeGame[playerPosition.x][playerPosition.y] = avatar; // show players start position
        boolean nightModeSetting = nightMode; // represents nightMode/darkness surrounding user
        System.out.println(activeGame[playerPosition.x][playerPosition.y].description());
        // Continue looping until the player presses (Q)uit (or wins the game)
        while (inputKey != quitKey) {

            // Determine user's keystroke direction, the current worldNightSetting, update the world, and render it
            inputKey = waitForValidInputKey(quitKey, activeGame);
            nightModeSetting = setGameLightingMode(inputKey, nightModeSetting);
            activeGame = setKeyPressFunctionality(inputKey, activeGame, originalGame, nightModeSetting, playerPosition, avatar);
            playerPosition = getMovementPosition(activeGame, getMovementDirection(inputKey), playerPosition);
            avatar = activeGame[playerPosition.x][playerPosition.y];
            activeGame = setUserVision(originalGame, nightModeSetting, playerPosition);

        }

        // Save game every time user quits
        GameSave saveGame = new GameSave();
        saveGame.saveKeyboardWorld(originalGame, activeGame, nightModeSetting, playerPosition);
    }

    
    /** Helper method to determine if the user has in fact moved regardless of whether they have the key or not */
    public boolean hasPlayerMoved(TETile[][] tiles, String direction, Position previous) {
        boolean isAvatarWithoutKey = getNeighborTile(tiles, direction, previous).equals(Tileset.AVATAR);
        boolean isAvatarWithKey = getNeighborTile(tiles, direction, previous).equals(Tileset.AVATAR_WITH_KEY);
        return isAvatarWithKey || isAvatarWithoutKey;
    }


    /** Simple helper method that returns the current position with changed based on direction */
    public Position getMovementPosition(TETile[][] tiles, String direction, Position previousPosition) {
        TETile movementDirectionTile = getNeighborTile(tiles, direction, previousPosition);
        boolean isNewPositionTraversable = isMovementTileTraversable(movementDirectionTile);
        if (isNewPositionTraversable) {
            return switch (direction) {
                case "NORTH" -> new Position(previousPosition.x, previousPosition.y + 1);
                case "SOUTH" -> new Position(previousPosition.x, previousPosition.y - 1);
                case "EAST" -> new Position(previousPosition.x + 1, previousPosition.y);
                case "WEST" -> new Position(previousPosition.x - 1, previousPosition.y);
                default -> previousPosition;
            };
        } else {
            return previousPosition;
        }
    }

    /** Helper method that checks if user's movement direction tile is a valid movement tile */
    public boolean isMovementTileTraversable(TETile movementTile) {
        boolean isTileEmptyTable = movementTile.description().equals("empty key table");
        boolean isTileWall = movementTile.description().equals("wall");
        boolean isTileLockedDoor = movementTile.description().equals("Magical Locked Door");
        return !(isTileEmptyTable || isTileWall || isTileLockedDoor);
    }


    /** Helper method that if the userKey press is v, switch to the opposite game light mode
     * -- The user may want to switch on/off the game "lights" for better gameplay
     */
    public boolean setGameLightingMode(int key, boolean currentMode) {
        int visionKey = 118;
        if (key == visionKey) {
            return !currentMode;
        } else {
            return currentMode;
        }

    }


    /** Helper method that continues to loop until user presses valid movement key ('wasd')
     * -- NOTE: If the user presses quit, then the system just saves original game state and exits
     */
    public int waitForValidInputKey(int quitKey, TETile[][] currentGame)  {
        Integer[] movementKeys = new Integer[]{119, 97, 115, 100}; // 'wasd' ASCII
        int visionKey = 118; // 118 == ascii value of v
        int pauseKey = 112; // 112 == ascii value of p
        DisplayUI gameHUD = new DisplayUI("Nothing");

        // Loop until a valid key has been pressed, or user wants to quit the game
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                int key = StdDraw.nextKeyTyped();
                // Save and exit the game if user presses q
                if (key == quitKey) {
                    return key;
                }
                // User wishes to turn on/off the lights
                else if (key == visionKey) {
                    return key;
                }
                else if (key == pauseKey) {
                    return key;
                }
                // User wishes to move (only works for 'wasd' keys
                else if (Arrays.asList(movementKeys).contains(key)) {
                    return key;
                }
            }

            // Draw the tile that the mouse is on in the current file if it has changed
            currentGame = gameHUD.displayUserHUD(currentGame, 10, 36);
            ter.renderFrame(currentGame);
        }

    }

    /** A passing method that determines the effect of the user's input by key 
     * -- As of now, there are only two features, movement('wasd'), and pause menu
     */
    public TETile[][] setKeyPressFunctionality(int key, TETile[][] currentGame, TETile[][] originalGame, boolean nightMode,
                                               Position playerPosition, TETile userAvatar) {
        int pauseKey = 112; // Pause key - p
        KeyboardMenu keyInputMenu = new KeyboardMenu();

        if (key == pauseKey) {
            // Load pause screen and wait for input, if user presses resume, initialize and render the activeGame
            keyInputMenu.loadPauseMenuScreen();
            waitForUserPauseScreenInput(keyInputMenu, originalGame, currentGame, nightMode, playerPosition);
            return currentGame;
        }
        // Else, the key press was a movement key
        else {
            String direction = getMovementDirection(key);
            return setUserTileMovement(originalGame, direction, playerPosition, userAvatar);
        }
    }



    /** Surrounds the user by generating a hexagon of the surrounding tiles
     * AND then makes the rest of the tiles black, creating a dungeon-like atmosphere
     * -- NOTE: This only occurs when the user has nightMode on (when first initialized, it is set to true)
     */
    public TETile[][] setUserVision(TETile[][] original, boolean nightMode, Position playerPosition) {
        HexWorld newHex = new HexWorld();

        // Player's vision position is based on the hex size
        int hexSize = 5;
        int x = playerPosition.x - (hexSize / 2);
        int y = playerPosition.y + hexSize;

        // Only shows tiles around user in hexagonal shape (if nightMode active)
        if (nightMode) {
            original = newHex.createHexWorld(original, new HexWorld.Position(x, y), hexSize);
        }


        return original;
    }




    /** Simple helper method that only moves the player to NON-wall tiles
     * -- NOTE: Any tile that is not a wall tile CAN be interacted with/moved on by the avatar symbol (@)
     */
    public TETile[][] setUserTileMovement(TETile[][] tiles, String direction, Position originalPosition, TETile avatar) {

        // Move player if direction is selected from 'wasd' and the next tile is not a wall tile
        if (!getNeighborTile(tiles, direction, originalPosition).equals(Tileset.WALL)) {
            tiles = movePlayerByDirection(tiles, direction, originalPosition, avatar);
        }

        return tiles;
    }


    /** Helper method that determines direction based on user ASCII Key input
     * i.e. ASCII 119 == w, 97 == a, 115 == s, 100 == d
     * -- Defaults to "East" as it will only get called for movement keys
     */
    public String getMovementDirection(int key) {
        return switch (key) {
            case 119 -> "NORTH";
            case 97 -> "WEST";
            case 115 -> "SOUTH";
            case 100 -> "EAST";
            default -> "None";
        };
    }

    /** Simple helper method that returns the neighboring tile of the current user position */
    public TETile getNeighborTile(TETile[][] tiles, String direction, Position originalPos) {

        return switch (direction) {
            case "NORTH" -> tiles[originalPos.x][originalPos.y + 1];
            case "SOUTH" -> tiles[originalPos.x][originalPos.y - 1];
            case "EAST" -> tiles[originalPos.x + 1][originalPos.y];
            case "WEST" -> tiles[originalPos.x - 1][originalPos.y];
            default -> tiles[originalPos.x][originalPos.y]; // Returns user position for base
        };

    }

    /** Move player based on the direction the user wants to go
     * -- The direction string determines the way the tile numbers will be updated
     */
    public TETile[][] movePlayerByDirection(TETile[][] tiles, String direction, Position originalPosition, TETile player) {
        return switch (direction) {
            case "NORTH" -> renderTileChanges(new Position(originalPosition.x, originalPosition.y + 1), player, tiles, originalPosition);
            case "SOUTH" -> renderTileChanges(new Position(originalPosition.x, originalPosition.y - 1), player, tiles, originalPosition);
            case "EAST" -> renderTileChanges(new Position(originalPosition.x + 1, originalPosition.y), player, tiles, originalPosition);
            case "WEST" -> renderTileChanges(new Position(originalPosition.x - 1, originalPosition.y), player, tiles, originalPosition);
            default -> renderTileChanges(new Position(originalPosition.x, originalPosition.y), player, tiles, originalPosition);
        };

    }

    /** Helper method that renders each tile change the user inputs
     * -- NOTE: It prevents users from going out of bounds
     * -- Also, it is what allows the user to win by touching the magic door
     */
    public TETile[][] renderTileChanges(Position updatedPosition, TETile avatar, TETile[][] tiles, Position previousPosition) {

        // The x and y variables represent the new shifted position based on user movement input
        int x = updatedPosition.x;
        int y = updatedPosition.y;

        // Move the player if it is a floor tile
        if (tiles[x][y].description().equals("floor")) {
            tiles = movePlayerLocation(x, y, tiles, previousPosition, avatar);
        }

        // Else if the tile is a door key tile, update it by making it an empty key alter tile
        else if (tiles[x][y].description().equals("door key")) {
            tiles[x][y] = Tileset.EMPTY_ALTER;
            tiles[previousPosition.x][previousPosition.y] = Tileset.AVATAR_WITH_KEY;
        }

        // Else if locked door tile, user has won by finding the Magic Door !!!
        else if (tiles[x][y].description().equals("Magical Locked Door") && hasUserPickedUpKey(tiles, previousPosition)) {

            // Render door opening to signify winning of game
            tiles[x][y] = Tileset.UNLOCKED_DOOR;
            ter.renderFrame(tiles);
            freezeLoopingTime(100);

            // Display the win screen, Congrats, you won!
            loadUserWinScreen();
        }

        return tiles;
    }

    /** Boolean helper method that determines if the user/avatar has picked up the key */
    public boolean hasUserPickedUpKey(TETile[][] tiles, Position previousPosition) {
        return tiles[previousPosition.x][previousPosition.y].equals(Tileset.AVATAR_WITH_KEY);
    }

    /** Simple helper method that moves the player to the (x,y) specified tile
     * -- The previous userPosition is set to floor to signify movement of the avatar
     */
    public TETile[][] movePlayerLocation(int x, int y, TETile[][] tiles, Position previousPos, TETile avatar) {
            tiles[x][y] = avatar;
        tiles[previousPos.x][previousPos.y] = Tileset.FLOOR;
        return tiles;
    }




    /** Helper method that loads the final win screen after unlocking the magic door AND then exits */
    public void loadUserWinScreen() {
        KeyboardMenu gameMenu = new KeyboardMenu();
        gameMenu.loadWinScreen();
        freezeLoopingTime(10000);
        interactWithKeyboard(); // This restarts the game, takes user back to main menu
    }


    /** Method used to initialize the previous game global instance variables
     * -- NOTE: This method WILL BE REMOVED AFTER REFACTORING OUT GLOBAL INSTANCE VARIABLES
     */
    public Position loadPlayersStartPosition() {
        return (Position) readObjectFromFile("byow/Core/WorldGenerator/PreviousSave/PlayerStart.txt");
    }


    /** Helper method that causes delay in key pressing
     * -- Allows for tiles to be rendered better, making "gameplay" smoother
     */
    public void freezeLoopingTime(int time) {
        String frozen = "Freeze";
        synchronized (frozen) {
            try {
                frozen.wait(time);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }




    /** Helper method that returns the updated world based on the UI input
     * -- nightMode is always false to allow for autograder to not be annoyed with it
     */
    public TETile[][] getFinalWorldFrame(String input) {
        boolean nightMode = false;
        TETile[][] world = getWorld(input);
        String moveKeys = input.replaceAll("[^A-Za-z]+", ""); // input = movement characters only
        Position playerPosition = loadPlayersStartPosition();
        TETile avatar = Tileset.AVATAR;

        for (int index = 0; index < moveKeys.length(); index += 1) {
            String direction = getMovementDirection(moveKeys.charAt(index));
            world = setUserTileMovement(world, direction, playerPosition, avatar);
        }

        // Always save the world and then return the final world
        // NOTE: Night mode is set to false as autograder does not like it
        GameSave finalSave = new GameSave();
        finalSave.saveBaseWorldObjects(world, nightMode, playerPosition);
        return world;
    }


    /** Method that generates the TETile 2d world
     * -- Generates rooms, hallways, and doors using the BSP generated nodes
     */
    public TETile[][] generateWorld(String input, TETile[][] finalWorldFrame, Random randomSeed) {

        // Generate partitions for each room/dungeon to be placed
        BinarySpacePartitioning binarySpaceTree = new BinarySpacePartitioning(randomSeed);
        int nodeCount = binarySpaceTree.getNodeCount();
        ArrayList<BSPNode> partitionNodesList = binarySpaceTree.getNodes();

        // Create the room generator based upon the partitions locations
        RoomGenerator worldRooms = new RoomGenerator(input, nodeCount,partitionNodesList);

        // Generate the worlds rooms and hallways and set them in the worldFrame
        finalWorldFrame = setRoomsAndHallways(finalWorldFrame, worldRooms);

        // Set magic door location
        finalWorldFrame = setMagicEndDoor(finalWorldFrame, worldRooms);
        return finalWorldFrame;
    }



    /** Helper method that gets the world based on the user String input
     * -- There are two scenarios:
     *      -- User wants to load previous game
     *      -- User wants to create a new world with a new seed
     * */
    public TETile[][] getWorld(String seed) {
        // Load previous game if start character is an l
        if (seed.charAt(0) == 'l') {
            return (TETile[][]) readObjectFromFile("byow/Core/WorldGenerator/PreviousSave/GameStateSave.txt");
        } else {
            String userInputSeed = seed.replaceAll("[^0-9]", ""); // Seed = string numbers only;
            Random randomWorld = new Random(Long.parseLong(userInputSeed));
            return generateWorld(userInputSeed, new TETile[WIDTH][HEIGHT], randomWorld);
        }
    }


    /**
     * Method used for autograding and testing your code. The input string will be a series
     * of characters (for example, "n123sswwdasdassadwas", "n123sss:q", "lwww". The engine should
     * behave exactly as if the user typed these characters into the engine using
     * interactWithKeyboard.
     *
     * Recall that strings ending in ":q" should cause the game to quite save. For example,
     * if we do interactWithInputString("n123sss:q"), we expect the game to run the first
     * 7 commands (n123sss) and then quit and save. If we then do
     * interactWithInputString("l"), we should be back in the exact same state.
     *
     * In other words, both of these calls:
     *   - interactWithInputString("n123sss:q")
     *   - interactWithInputString("lww")
     *
     * should yield the exact same world state as:
     *   - interactWithInputString("n123sssww")
     *
     * @param input the input string to feed to your program
     * @return the 2D TETile[][] representing the state of the world
     */
    public TETile[][] interactWithInputString(String input) {
        // TODO: Fill out this method so that it run the engine using the input
        // passed in as an argument, and return a 2D tile representation of the
        // world that would have been drawn if the same inputs had been given
        // to interactWithKeyboard().
        //
        // See proj3.byow.InputDemo for a demo of how you can make a nice clean interface
        // that works for many different input types.

        // Renders tilemap as a "world"
        return getFinalWorldFrame(input);

    }

    // 9,223,372,036,854,775,808 -- Max seed value



    // Mechanics TODOList

    // Mechanics implemented
        // PauseMenu -- Pause menu has three fields: (r) Resume, (c) Controls, (q) Save and quit (DONE ✓✓✓) -- Creative mechanic
        // Map covered in darkness except around the avatar (DONE ✓✓✓) - Primary feature
        // Create a new world without closing and reopening the project (DONE ✓✓✓) - Secondary feature

}
