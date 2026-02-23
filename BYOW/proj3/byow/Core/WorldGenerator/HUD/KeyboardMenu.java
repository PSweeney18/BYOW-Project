package byow.Core.WorldGenerator.HUD;

import edu.princeton.cs.introcs.StdDraw;
import edu.princeton.cs.introcs.Stopwatch;

import java.awt.*;
import java.util.Objects;


public class KeyboardMenu {


    /** Loads the java canvas and draws the main menu screen
     * -- Calls the method drawMainMenuHelper, to simplify code readability
     */
    public void loadMainScreen() {
        setCanvasFrame();
        Font titleFont = new Font("Arial", Font.BOLD, 20);
        Font menuFont = new Font("Arial", Font.BOLD, 15);
        drawMainMenuHelper(titleFont, menuFont);
    }


    /** Helper method that uses the input fonts to create the text for the main menu */
    public void drawMainMenuHelper(Font titleFont, Font menuSubtitleFont) {
        StdDraw.setFont(titleFont);
        loadInputScreen(0.5, 0.75, "CS61B: The Game");
        StdDraw.setFont(menuSubtitleFont);
        loadInputScreen(0.5, 0.60, "New Game (N)");
        loadInputScreen(0.5, 0.55, "Load Game (L)");
        loadInputScreen(0.5, 0.50, "Quit (Q)");
    }

    /** Helper method that resets the Canvas when writing something new on the screen */
    public void setCanvasFrame() {
        StdDraw.setCanvasSize(1250, 650);
        StdDraw.clear(Color.BLACK);
        StdDraw.setPenColor(Color.white);
    }

    /** A primary helper method that writes the particular phrase on the screen */
    public void loadInputScreen(double x, double y, String phrase) {
        StdDraw.text(x, y, phrase);
        StdDraw.show();
    }


    /** Draws a statement on the screen, asking user to enter a new world seed
     * -- Tracks key presses, typing each key on the screen when pressed
     * NOTE: Each key press updates the global user seed variable
     */
    public void loadUserSeedQuery() {
        StdDraw.setFont(new Font("Arial", Font.BOLD, 15));
        loadInputScreen(0.5, 0.25, "Enter Seed: ");
        loadInputScreen(0.5, 0.1, "Press s to create new world.");
    }



    /** Creates new seed for world generation, typing each user defined character on screen */
    public String drawUsersKeyBoardInput() {
        double xLineSpacing = 0.4;
        StringBuilder newWorldSeed = new StringBuilder();

        // Continue looping, drawing every key on screen until user presses s - 83
        while (!StdDraw.isKeyPressed(83)) {
            String nextCharacterTyped = getNextPressedCharacter();
            // Only draw NON-blank characters
            if (!Objects.equals(nextCharacterTyped, "")) {
                loadInputScreen(xLineSpacing, 0.20, nextCharacterTyped);
                xLineSpacing += 0.02;
            }
            newWorldSeed.append(nextCharacterTyped);
        }
        return newWorldSeed.toString();
    }

    /**
     * Helper method that returns string value for the next char typed
     * -- The only characters being returned are numbers for the seed
     * -- The int value 49 corresponds to 1 on the keyboard,
     * hence 48 is subtracted from each character value
     * -- NOTE: Method returns blank if the user has not typed anything
     */
    public String getNextPressedCharacter() {
        if (StdDraw.hasNextKeyTyped()) {
            int nextCharAscii = StdDraw.nextKeyTyped();
            if (nextCharAscii > 47 && nextCharAscii < 58) {
                return String.valueOf(nextCharAscii - 48);
            }
        }
        return "";
    }

    /** Method generates the win screen to be displayed upon winning */
    public void loadWinScreen() {
        setCanvasFrame();
        Font winFont = new Font("Arial", Font.BOLD, 20);
        StdDraw.setFont(winFont);
        loadInputScreen(0.5, 0.75, "You left the place, good job you win.");

    }

    /** Method used to generate the pause screen when user wants to pause the game */
    public void loadPauseMenuScreen() {
        setCanvasFrame();
        Font pauseFont = new Font("Arial", Font.BOLD, 20);
        Font menuFont = new Font("Arial", Font.BOLD, 15);
        StdDraw.setPenColor(173, 216, 230);
        StdDraw.setFont(pauseFont);
        loadInputScreen(0.5, 0.80, "---- Paused Game ----");
        StdDraw.setFont(menuFont);
        loadInputScreen(0.5, 0.60, "(r) Resume");
        loadInputScreen(0.5, 0.55, "(c) Controls");
        loadInputScreen(0.5, 0.50, "(e) Save and Exit");
    }

    /** Method used to create the controls screen when user wants to see the game controls */
    public void loadControlMenuScreen() {
        setCanvasFrame();
        Font titleFont = new Font("Arial", Font.PLAIN, 25);
        Font menuFont = new Font("Arial", Font.PLAIN, 15);
        StdDraw.setPenColor(173, 216, 230);
        StdDraw.setFont(titleFont);
        loadInputScreen(0.5, 0.80, "Controls");
        StdDraw.setPenRadius(0.2);
        StdDraw.setFont(menuFont);
        // TODO: Add more movement keys (i.e. ijkl, arrow keys, ect.)
        loadInputScreen(0.5, 0.60, "-------- Movement Keys -------");
        loadInputScreen(0.5, 0.55, "WASD");
        loadInputScreen(0.5, 0.40, "-------- Command Keys -------");
        loadInputScreen(0.5, 0.35, "v : Turns the 'lights' on and off");
        loadInputScreen(0.5, 0.10, "Press r to Resume the game or e to Save and Exit");

    }


}
