import java.awt.Color; // Import the Color class to use colors for drawing
import java.awt.event.KeyEvent; // Import KeyEvent for handling keyboard input
import java.util.ArrayList; // Import ArrayList to store the stages

public class Game { // Define the Game class
    private int stageIndex; // Variable to store the current stage index
    private ArrayList<Stage> stages; // List to store all the stages
    private Map map; // Variable to store the map object
    private Player player; // Variable to store the player object
    
    private int deathNumber; // Variable to track the number of player deaths
    private double gameTime; // Variable to store the elapsed game time
    private double resetTime; // Variable to track reset time for game reset functionality
    private boolean resetGame; // Variable to check if the game needs to be reset
    
    private boolean gameOver; // Variable to check if the game is over
    private double pauseTime; // Variable to store pause time during game reset or stage transition
    private double stagePassTime; // Variable to track time after passing a stage
    private boolean stagePassed; // Variable to check if the stage is passed
    private boolean helpButton; // Variable to check if the help button is pressed
    
    // Game state constants to define various states of the game
    private static int STATE_PLAYING = 0; // State when the game is playing
    private static int STATE_STAGE_PASSED = 1; // State when a stage is passed
    private static int STATE_FINISHED = 2; // State when the game is finished
    private static int STATE_RESETTING = 3; // State when the game is resetting
    
    private int currentState; // Variable to store the current state of the game
    
    private double lastRestartTime = 0; // Variable to store the time of the last restart
    private double restartCooldown = 0.1; // Variable to set the cooldown time between restarts

    // Constructor to initialize the game with a list of stages
    public Game(ArrayList<Stage> stages) {
        this.stages = stages; // Initialize stages with the passed list of stages
        this.stageIndex = 0; // Start from the first stage
        this.deathNumber = 0; // Set the death number to 0
        this.gameTime = 0; // Initialize game time to 0
        this.resetTime = 0; // Initialize reset time to 0
        this.resetGame = false; // Set reset game flag to false
        this.gameOver = false; // Set game over flag to false
        this.pauseTime = 0; // Initialize pause time to 0
        this.stagePassTime = 0; // Initialize stage pass time to 0
        this.stagePassed = false; // Set stage passed flag to false
        this.currentState = STATE_PLAYING; // Set initial state to playing
        this.helpButton = false; // Set help button flag to false

        this.player = new Player(0, 0); // Initialize player at (0, 0) position
        this.map = new Map(stages.get(stageIndex), player); // Initialize the map with the current stage and player
    }

    // Method to handle the game loop
    public void play() {
        map.draw(); // Draw the map for the current stage
        handleInput(); // Call the method to handle player input

        // If the game is in the playing state, increment the game time
        if (currentState == STATE_PLAYING) {
            gameTime += 0.02; // Increment game time by 0.02 seconds per frame
        }

        // If the game is resetting, display a resetting message and wait
        if (currentState == STATE_RESETTING) {
            StdDraw.setPenColor(StdDraw.GREEN); // Set pen color to green for reset message
            StdDraw.filledRectangle(400, 300, 400, 100); // Draw a filled rectangle for the reset background
            
            StdDraw.setPenColor(StdDraw.WHITE); // Set pen color to white for text
            StdDraw.text(400, 320, "RESETTING GAME..."); // Display resetting message

            pauseTime += 0.02; // Increment pause time by 0.02 seconds
            if (pauseTime >= 2) { // If pause time exceeds 2 seconds, restart the game
                restart();
            }
            return; // Exit the method to avoid further game logic execution
        }

        // If the stage is passed, show a message and transition to the next stage
        if (currentState == STATE_STAGE_PASSED) {
            StdDraw.setPenColor(StdDraw.GREEN); // Set pen color to green for stage passed background
            StdDraw.filledRectangle(400, 300, 400, 100); // Draw a filled rectangle for stage passed background
            
            StdDraw.setPenColor(StdDraw.WHITE); // Set pen color to white for text
            StdDraw.text(400, 320, "You passed the stage"); // Display "Stage Passed" message
            StdDraw.text(400, 280, "But is the level over?!"); // Display "Is the level over?" message

            pauseTime += 0.02; // Increment pause time by 0.02 seconds
            if (pauseTime >= 2) { // If pause time exceeds 2 seconds, move to the next stage
                pauseTime = 0; // Reset pause time
                stageIndex++; // Move to the next stage

                if (stageIndex >= stages.size()) { // If all stages are completed, game is finished
                    currentState = STATE_FINISHED;
                } else {
                    this.player = new Player(0, 0); // Reset player to the initial position
                    this.map = new Map(stages.get(stageIndex), player); // Update the map for the new stage
                    currentState = STATE_PLAYING; // Set the state to playing
                }
            }
            return; // Exit the method to avoid further game logic execution
        }

        // If the game is finished, show the end game message
        if (currentState == STATE_FINISHED) {
            StdDraw.setPenColor(StdDraw.WHITE); // Set pen color to white for background
            StdDraw.filledRectangle(400, 300, 400, 300); // Draw the finished background
            
            StdDraw.setPenColor(StdDraw.GREEN); // Set pen color to green for finish button
            StdDraw.filledRectangle(400, 300, 400, 100); // Draw the finished button

            StdDraw.setPenColor(StdDraw.WHITE); // Set pen color to white for text
            StdDraw.text(400, 340, "CONGRATULATIONS   YOU   FINISHED   THE   LEVEL "); // Display finish message
            StdDraw.text(400, 300, "PRESS 'A' TO PLAY AGAIN!"); // Display message to press 'A' to replay
            StdDraw.text(400, 260, "You finished with " + deathNumber + " deaths in " + formatTime(gameTime)); // Display game stats

            if (StdDraw.isKeyPressed(KeyEvent.VK_A)) { // If 'A' key is pressed, restart the game
                restart();
            }

            if (StdDraw.isKeyPressed(KeyEvent.VK_Q)) { // If 'Q' key is pressed, end the game
                gameOver = true;
            }
            return; // Exit the method to avoid further game logic execution
        }

        // Check if the stage is passed, if so, change the state
        if (map.changeStage()) {
            currentState = STATE_STAGE_PASSED; // Set state to stage passed
            helpButton = false; // Reset help button state
            return; // Exit the method
        }

        // If the player dies, increment the death count and restart the stage
        if (map.getState() == Map.stateDead) {
            deathNumber++; // Increment death number
            map.restartStage(); // Restart the current stage
        }

        // If the mouse is pressed, handle mouse input for game controls
        if (StdDraw.isMousePressed()) {
            double mouseX = StdDraw.mouseX(); // Get the X position of the mouse
            double mouseY = StdDraw.mouseY(); // Get the Y position of the mouse

            if (mouseX >= 320 && mouseX <= 480 && mouseY >= 5 && mouseY <= 35) { // Check if the reset button is clicked
                resetGame = true; // Set reset game flag to true
                resetTime = StdDraw.mouseX(); // Store the current mouse X position as reset time
            } 
            else if (mouseX >= 210 && mouseX <= 290 && mouseY >= 70 && mouseY <= 100) { // Check if the help button is clicked
                helpButton = true; // Set help button flag to true
            } 
            else if (mouseX >= 510 && mouseX <= 590 && mouseY >= 70 && mouseY <= 100) { // Check if the restart button is clicked
                if (gameTime - lastRestartTime >= restartCooldown) { // Check if restart cooldown has passed
                    deathNumber++; // Increment death number
                    map.restartStage(); // Restart the stage
                    lastRestartTime = gameTime; // Set the last restart time
                }
            }
        } else { // If the mouse is not pressed, check if game needs to be reset
            if (resetGame) {
                resetGame = false; // Reset the game reset flag
                currentState = STATE_RESETTING; // Change state to resetting
                pauseTime = 0; // Reset pause time
                return; // Exit the method
            }
        }

        // If the help button is pressed, display the help message
        if (helpButton && stageIndex < stages.size()) {
            StdDraw.setPenColor(new Color(56, 93, 172)); // Set color for help message background
            StdDraw.filledRectangle(400, 55, 200, 13); // Draw the help message background
            
            StdDraw.setPenColor(StdDraw.WHITE); // Set pen color to white for text
            StdDraw.text(400, 55, stages.get(stageIndex).getHelp()); // Display the help text for the current stage
        }
    }

    // Method to handle user input for player movement and actions
    private void handleInput() {
        if (stageIndex >= stages.size()) return; // If all stages are completed, do nothing

        int[] keyCodes = stages.get(stageIndex).getKeyCodes(); // Get key codes for movement
        int rightKey = keyCodes[0]; // Get the right key code
        int leftKey = keyCodes[1]; // Get the left key code
        int upKey = keyCodes[2]; // Get the up key code

        // If the right key is pressed, move the player to the right
        if (StdDraw.isKeyPressed(rightKey)) {
            map.movePlayer('R'); // Move player right on the map
            if (stageIndex == 1){
                player.setElephantRight(false); // Set player to face left
            } else{
                player.setElephantRight(true); // Set player to face right
            }
        }

        // If the left key is pressed, move the player to the left
        if (StdDraw.isKeyPressed(leftKey)) {
            map.movePlayer('L'); // Move player left on the map
            if (stageIndex == 1){
                player.setElephantRight(true);
            }else{
                player.setElephantRight(false); // Set player to face left
            }
        }

        // If the up key is pressed and the player is on the ground, make the player jump
        if (upKey != -1 && StdDraw.isKeyPressed(upKey) && player.isOnGround()) {
            player.setVelocityY(stages.get(stageIndex).getVelocityY()); // Set player's Y velocity for jump
            player.setOnGround(false); // Set player to be in the air (not on ground)
        }

        // Special case for stage 2 where the player can jump regardless of ground state
        if (stageIndex == 2 && player.isOnGround()) {
            player.setVelocityY(stages.get(stageIndex).getVelocityY()); // Set Y velocity for jumping
            player.setOnGround(false); // Set player to be in the air
        }

        map.movePlayer('N'); // Continue moving the player with no direction change
    }

    // Method to format game time into a string of minutes, seconds, and milliseconds
    private String formatTime(double time) {
        int minutes = (int) (time / 60); // Calculate minutes
        int seconds = (int) (time % 60); // Calculate seconds
        int milliseconds = (int) ((time * 100) % 100); // Calculate milliseconds
        
        return String.format("%02d:%02d:%02d", minutes, seconds, milliseconds); // Return the formatted time string
    }

    // Method to restart the game and reset all variables
    public void restart() {
        stageIndex = 0; // Reset stage index to 0
        deathNumber = 0; // Reset death number to 0
        gameTime = 0; // Reset game time to 0
        resetTime = 0; // Reset reset time to 0
        resetGame = false; // Reset reset game flag
        gameOver = false; // Reset game over flag
        pauseTime = 0; // Reset pause time to 0
        stagePassTime = 0; // Reset stage pass time to 0
        stagePassed = false; // Reset stage passed flag
        currentState = STATE_PLAYING; // Set the game state to playing
        helpButton = false; // Reset help button flag
        lastRestartTime = 0; // Reset last restart time to 0

        this.player = new Player(0, 0); // Initialize player at the starting position
        this.map = new Map(stages.get(stageIndex), player); // Initialize map for the first stage
    }

    // Method to get the formatted game time as a string
    public String getGameTimeFormatted() {
        int minutes = (int) (gameTime / 60); // Calculate minutes
        int seconds = (int) (gameTime % 60); // Calculate seconds
        int milliseconds = (int) ((gameTime * 100) % 100); // Calculate milliseconds
        
        return String.format("%02d:%02d:%02d", minutes, seconds, milliseconds); // Return formatted time
    }

    // Method to get the current stage index
    public int getStageIndex() {
        return stageIndex; // Return the stage index
    }

    // Method to get the current stage
    public Stage getCurrentStage() {
        if (stageIndex < stages.size()) {
            return stages.get(stageIndex); // Return the current stage
        } else {
            return null; // Return null if there are no more stages
        }
    }

    // Method to get the total death count
    public int getDeathNumber() {
        return deathNumber; // Return the death number
    }

    // Method to get the current map
    public Map getMap() {
        return map; // Return the map object
    }

    // Method to check if the game is over
    public boolean isGameOver() {
        return gameOver; // Return whether the game is over
    }
}
