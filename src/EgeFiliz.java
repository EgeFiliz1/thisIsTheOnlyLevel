


import java.awt.Color; // Color class for setting colors
import java.awt.event.KeyEvent; // KeyEvent class for keyboard input
import java.util.ArrayList; // ArrayList class to store multiple stages


public class EgeFiliz {
    public static void main(String[] args) {
        int nullButton = -1; // -1 means no button for jumping in stage 3

        // Creating 5 different stages with specific settings
        Stage s1 = new Stage(-0.45, 3.65, 10, 0, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT, KeyEvent.VK_UP, "Arrow keys are required", "Arrow keys move player, press button and enter the second pipe");
        Stage s2 = new Stage(-0.45, 3.65, 10, 1, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_UP, "Not always straight forward", "Right and left buttons reversed");
        Stage s3 = new Stage(-2, 7, 21, 2, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT, nullButton, "A bit bouncy here", "You jump constantly");
        Stage s4 = new Stage(-0.45, 3.65, 10, 3, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT, KeyEvent.VK_UP, "Never gonna give you up", "Press button 5 times");
        Stage s5 = new Stage(-0.45, 3.65, 10, 4, KeyEvent.VK_H, KeyEvent.VK_F, KeyEvent.VK_T, "The center of your keyboard holds the key.", "Arrows broken, Try middle keys FTH");

        ArrayList<Stage> stages = new ArrayList<>(); // Create a list to hold all stages
        stages.add(s1); // Add stage 1 to the list
        stages.add(s2); // Add stage 2 to the list
        stages.add(s3); // Add stage 3 to the list
        stages.add(s4); // Add stage 4 to the list
        stages.add(s5); // Add stage 5 to the list

        Game game = new Game(stages); // Create a game object using the stages

        StdDraw.setCanvasSize(800, 600); // Set window size
        StdDraw.setXscale(0, 800); // Set X-axis range
        StdDraw.setYscale(0, 600); // Set Y-axis range
        StdDraw.enableDoubleBuffering(); // Enable smooth graphics

        while (true) { // Game loop runs forever
            StdDraw.clear(); // Clear the screen

            StdDraw.setPenColor(new Color(56, 93, 172)); // Set background bar color
            StdDraw.filledRectangle(400, 60, 400, 60); // Draw top background bar

            StdDraw.setPenColor(StdDraw.WHITE); // Set text color to white

            // Draw Help button
            StdDraw.text(250, 85, "Help");
            StdDraw.rectangle(250, 85, 40, 15);

            // Draw Restart button
            StdDraw.text(550, 85, "Restart");
            StdDraw.rectangle(550, 85, 40, 15);

            // Draw Reset Game button
            StdDraw.text(400, 20, "RESET THE GAME");
            StdDraw.rectangle(400, 20, 80, 15);

            // Show Death count and Stage number labels
            StdDraw.text(700, 75, "Deaths: ");
            StdDraw.text(700, 50, "Stage: ");

            // Show game time
            StdDraw.text(100, 50, game.getGameTimeFormatted());

            // Show current level (always level 1 in this design)
            StdDraw.text(100, 75, "Level: 1");

            Stage currentStage = game.getCurrentStage(); // Get current stage object
            if (currentStage != null) {
                StdDraw.text(400, 85, "Clue:"); // Show clue label
                StdDraw.text(400, 55, currentStage.getClue()); // Show stage clue
                StdDraw.setPenColor(StdDraw.WHITE); // Reset pen color

                // Show number of deaths and current stage index (1-based)
                StdDraw.text(750, 75, String.valueOf(game.getDeathNumber()));
                StdDraw.text(750, 50, String.valueOf(game.getStageIndex() + 1));
            }

            game.play(); // Run game logic and drawing

            if (game.isGameOver()) {
                System.exit(0); // Exit the game if it's over
            }

            StdDraw.show(); // Display the frame
            StdDraw.pause(20); // Pause for 20 milliseconds (controls game speed)
        }
    }
}
