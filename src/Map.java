// Class representing the game map with all environmental elements and game logic
public class Map {
    // Reference to the Stage object which contains game settings
    private Stage stage;
    // Reference to the Player object which represents the player character
    private Player player;
    
    // 2D array defining all obstacle rectangles in the map (x1,y1,x2,y2 coordinates)
    private int[][] obstacles = {
        new int[]{0, 120, 120, 270}, new int[]{0, 270, 168, 330},
        new int[]{0, 330, 30, 480}, new int[]{0, 480, 180, 600},
        new int[]{180, 570, 680, 600}, new int[]{270, 540, 300, 570},
        new int[]{590, 540, 620, 570}, new int[]{680, 510, 800, 600},
        new int[]{710, 450, 800, 510}, new int[]{740, 420, 800, 450},
        new int[]{770, 300, 800, 420}, new int[]{680, 240, 800, 300},
        new int[]{680, 300, 710, 330}, new int[]{770, 180, 800, 240},
        new int[]{0, 120, 800, 150}, new int[]{560, 150, 800, 180},
        new int[]{530, 180, 590, 210}, new int[]{530, 210, 560, 240},
        new int[]{320, 150, 440, 210}, new int[]{350, 210, 440, 270},
        new int[]{220, 270, 310, 300}, new int[]{360, 360, 480, 390},
        new int[]{530, 310, 590, 340}, new int[]{560, 400, 620, 430}
    };
    
    // Array defining the button rectangle (x1,y1,x2,y2)
    private int[] button = new int[]{400, 390, 470, 410};
    // Array defining the button's base/platform rectangle
    private int[] buttonFloor = new int[]{400, 390, 470, 400};
    // 2D array defining the start pipe rectangles (entrance point for player)
    private int[][] startPipe = {
        new int[]{115, 450, 145, 480},
        new int[]{110, 430, 150, 450}
    };
    // 2D array defining the exit pipe rectangles (goal point for player)
    private int[][] exitPipe = {
        new int[]{720, 175, 740, 215},
        new int[]{740, 180, 770, 210}
    };
    // 2D array defining all spike trap rectangles (instant death for player)
    private int[][] spikes = {
        new int[]{30, 333, 50, 423}, new int[]{121, 150, 207, 170},
        new int[]{441, 150, 557, 170}, new int[]{591, 180, 621, 200},
        new int[]{750, 301, 769, 419}, new int[]{680, 490, 710, 510},
        new int[]{401, 550, 521, 570}
    };
    // Array defining the timer display area rectangle (top UI section)
    private int[] timerArea = new int[]{0, 0, 800, 120};
    // Array defining the door rectangle (blocks exit until button is pressed)
    private int[] door = new int[]{685, 180, 700, 240};
    
    // Counter for how many times the button has been pressed
    private int buttonPressNum;
    // Flag indicating if the door is open (allows exit)
    private boolean isDoorOpen;
    // Flag indicating if button is currently being pressed
    private boolean isButtonPressed = false;
    
    // Animation control for door opening sequence
    private boolean isPlayingDoorAnimation = false;
    // Current frame of door animation
    private int doorAnimationStep = 0;
    // Total frames for door animation
    private int doorAnimationTotalSteps = 30;
    // Original door coordinates before animation
    private int[] doorOriginal;
    
    // Game state constants
    public static int statePlaying = 0;  // Game is in progress
    public static int stateCompleted = 1;  // Player reached exit
    public static int stateDead = 2;  // Player died
    
    // Current state of the game
    private int currentState;
    
    // Constructor initializes map with stage and player references
    public Map(Stage stage, Player player) {
        this.stage = stage;  // Set stage reference
        this.player = player;  // Set player reference
        this.buttonPressNum = 0;  // Initialize button press counter
        this.isDoorOpen = false;  // Door starts closed
        this.isButtonPressed = false;  // Button starts unpressed
        this.currentState = statePlaying;  // Game starts in playing state
        this.doorOriginal = door.clone();  // Save original door coordinates
        
        // Position player at the start pipe when game begins
        player.respawn(new int[]{startPipe[0][0], startPipe[0][1], startPipe[0][2], startPipe[0][3]});
    }
    
    // Main method for moving player and handling game physics
    public void movePlayer(char direction) {
        // Calculate next position based on current position
        double nextX = player.getX();
        double nextY = player.getY();
        double velocityY = player.getVelocityY();
        
        // Apply gravity to vertical velocity
        velocityY += stage.getGravity();
        nextY += velocityY;
        
        // Update player's vertical velocity
        player.setVelocityY(velocityY);
        
        // Handle horizontal movement based on input direction
        if (direction == 'R') {  // Move right
            nextX += stage.getVelocityX();
        } else if (direction == 'L') {  // Move left
            nextX -= stage.getVelocityX();
        }
        
        // Check if player is standing on any ground surface
        boolean onGround = false;
        for (int[] obstacle : obstacles) {
            // Check if player's bottom edge is touching an obstacle's top edge
            if (player.getX() + player.getWidth()/4 >= obstacle[0] && 
                player.getX() - player.getWidth()/4 <= obstacle[2] &&
                Math.abs(player.getY() - player.getHeight()/4 - obstacle[3]) < 3 &&
                player.getY() - player.getHeight()/4 >= obstacle[3]) {
                onGround = true;
                break;  // Stop checking if ground found
            }
        }
        
        // Special check for button platform collision
        if (player.getX() + player.getWidth()/4 >= button[0] && 
            player.getX() - player.getWidth()/4 <= button[2] &&
            Math.abs(player.getY() - player.getHeight()/4 - button[3]) < 3 &&
            player.getY() - player.getHeight()/4 >= button[3] - 5) {
            
            // Press button if player lands on it and it wasn't pressed
            if (!isButtonPressed) {
                pressButton();
            }
        }
        
        // Update player's on-ground status
        player.setOnGround(onGround);
        
        // Reset vertical velocity if on ground (stop falling)
        if (onGround && velocityY < stage.getGravity()) {
            player.setVelocityY(0);
            nextY = player.getY();  // Prevent sinking into ground
        }
        
        // Check for horizontal collisions with obstacles
        boolean collisionX = false;
        for (int[] obstacle : obstacles) {
            if (checkCollision(nextX, player.getY(), obstacle)) {
                collisionX = true;
                break;
            }
        }
        
        // Check collision with door if it's still closed
        if (!isDoorOpen && checkCollision(nextX, player.getY(), door)) {
            collisionX = true;
        }
        
        // Only move horizontally if no collision detected
        if (!collisionX) {
            player.setX(nextX);
        }

        // Additional button press check (alternative implementation)
        if (checkCollision(player.getX(), player.getY(), button) && !isButtonPressed) {
            pressButton();
        }
    
        // Reset button state if player moves off button
        if (!checkCollision(player.getX(), player.getY(), button)) {
            isButtonPressed = false;
        }
        
        // Check for vertical collisions with obstacles
        boolean collisionY = false;
        for (int[] obstacle : obstacles) {
            if (checkCollision(player.getX(), nextY, obstacle)) {
                collisionY = true;
                
                // Handle landing on top of obstacle
                if (velocityY < 0 && player.getY() - player.getHeight()/4 > obstacle[3]) {
                    player.setY(obstacle[3] + player.getHeight()/4);
                    player.setVelocityY(0);
                } 
                // Handle hitting obstacle from below (bounce)
                else if (velocityY > 0 && player.getY() + player.getHeight()/4 < obstacle[1]) {
                    player.setY(obstacle[1] - player.getHeight()/4);
                    player.setVelocityY(-player.getVelocityY() * 0.5);  // Bounce with damping
                }
                break;
            }
        }
        
        // Check vertical collision with door if closed
        if (!isDoorOpen && checkCollision(player.getX(), nextY, door)) {
            collisionY = true;
            
            // Handle landing on top of door
            if (velocityY < stage.getGravity() && player.getY() - player.getHeight()/4 > door[3] - 5) {
                player.setY(door[3] + player.getHeight()/4);
                player.setVelocityY(0);
            }
        }
        
        // Only move vertically if no collision detected
        if (!collisionY) {
            player.setY(nextY);
        }
        
        // Check for deadly spike collisions
        for (int[] spike : spikes) {
            if (checkCollision(player.getX(), player.getY(), spike)) {
                currentState = stateDead;  // Player dies on spike contact
                return;
            }
        }
        
        // Check if player reached exit pipe (only if door is open)
        if (isDoorOpen && 
            player.getX() + player.getWidth()/4 >= exitPipe[0][0] && 
            player.getX() - player.getWidth()/4 <= exitPipe[0][2] && 
            player.getY() + player.getHeight()/4 >= exitPipe[0][1] && 
            player.getY() - player.getHeight()/4 <= exitPipe[0][3]) {
            currentState = stateCompleted;  // Level complete
        }
        
        // Final button state check (resets if player leaves button)
        if (!(player.getX() + player.getWidth()/4 >= button[0] && 
              player.getX() - player.getWidth()/4 <= button[2] && 
              player.getY() + player.getHeight()/4 >= button[1] && 
              player.getY() - player.getHeight()/4 <= button[3])) {
            isButtonPressed = false;
        }
    }
    
    // Helper method to check collision between player and rectangle
    private boolean checkCollision(double nextX, double nextY, int[] obstacle) {
        // Check if player's bounding box intersects with obstacle's rectangle
        return nextX + player.getWidth()/4 > obstacle[0] && 
               nextX - player.getWidth()/4 < obstacle[2] && 
               nextY + player.getHeight()/4 > obstacle[1] && 
               nextY - player.getHeight()/4 < obstacle[3];
    }
    
    // Check if player completed the stage
    public boolean changeStage() {
        return currentState == stateCompleted;
    }
    
    // Handle button press logic
    public void pressButton() {
        buttonPressNum++;  // Increment press counter
        isButtonPressed = true;  // Mark button as pressed
        
        // Special case for Stage 4 (index 3) requiring 5 button presses
        if (stage.getStageNumber() == 3) {
            if (buttonPressNum >= 5) {
                if (!isDoorOpen) {
                    isDoorOpen = true;  // Open door
                    isPlayingDoorAnimation = true;  // Start animation
                    doorAnimationStep = 0;  // Reset animation counter
                }
            }
        } else {
            // Normal behavior - open door on first press
            if (!isDoorOpen) {
                isDoorOpen = true;
                isPlayingDoorAnimation = true;
                doorAnimationStep = 0;
            }
        }
    }
    
    // Reset stage to initial state
    public void restartStage() {
        // Respawn player at start pipe
        player.respawn(new int[]{startPipe[0][0], startPipe[0][1], startPipe[0][2], startPipe[0][3]});
        // Reset all game state variables
        buttonPressNum = 0;
        isDoorOpen = false;
        isButtonPressed = false;
        currentState = statePlaying;
        isPlayingDoorAnimation = false;
        doorAnimationStep = 0;
        door = doorOriginal.clone();  // Restore original door position
    }
    
    // Get current game state
    public int getState() {
        return currentState;
    }
    
    // Get player reference
    public Player getPlayer() {
        return player;
    }
    
    // Draw all map elements and game objects
    public void draw() {
        // Draw all obstacle platforms
        StdDraw.setPenColor(stage.getColor());
        for (int[] obstacle : obstacles) {
            StdDraw.filledRectangle(
                (obstacle[0] + obstacle[2]) / 2.0,  // Center X
                (obstacle[1] + obstacle[3]) / 2.0,  // Center Y
                (obstacle[2] - obstacle[0]) / 2.0,  // Half width
                (obstacle[3] - obstacle[1]) / 2.0   // Half height
            );
        }

        // Draw button (only if player isn't touching it)
        if (!(player.getX() >= button[0] - player.getWidth() / 4 && player.getX() <= button[2] + player.getWidth() / 4 &&
        player.getY() >= button[1] - player.getHeight() / 4 && player.getY() <= button[3] + player.getHeight() / 4)) {

            // Draw upper button as red rectangle
            StdDraw.setPenColor(StdDraw.RED);
            StdDraw.filledRectangle(
                    (button[0] + button[2]) / 2.0, 
                    (button[1] + button[3]) / 2.0, 
                    (button[2] - button[0]) / 2.0, 
                    (button[3] - button[1]) / 2.0
                );
        }

        // Draw button's base/platform as black rectangle
        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.filledRectangle(
                (buttonFloor[0] + buttonFloor[2]) / 2.0, 
                (buttonFloor[1] + buttonFloor[3]) / 2.0, 
                (buttonFloor[2] - buttonFloor[0]) / 2.0, 
                (buttonFloor[3] - buttonFloor[1]) / 2.0
            );
       
        // Draw the player character
        player.draw();
        
        // Draw start pipe (spawn point) as orange rectangles
        StdDraw.setPenColor(StdDraw.ORANGE);
        for (int[] pipe : startPipe) {
            StdDraw.filledRectangle(
                (pipe[0] + pipe[2]) / 2.0, 
                (pipe[1] + pipe[3]) / 2.0, 
                (pipe[2] - pipe[0]) / 2.0, 
                (pipe[3] - pipe[1]) / 2.0
            );
        }
        
        // Draw exit pipe (goal) as orange rectangles
        for (int[] pipe : exitPipe) {
            StdDraw.filledRectangle(
                (pipe[0] + pipe[2]) / 2.0, 
                (pipe[1] + pipe[3]) / 2.0, 
                (pipe[2] - pipe[0]) / 2.0, 
                (pipe[3] - pipe[1]) / 2.0
            );
        }
        
        // Draw all spike traps with appropriate orientations
        for (int i = 0 ; i < spikes.length ; i++){
            double centerX = (spikes[i][0] + spikes[i][2]) / 2.0;
            double centerY = ((spikes[i][1] + spikes[i][3]) / 2.0);
            double width = Math.abs(spikes[i][2] - spikes[i][0]);
            double height = Math.abs(spikes[i][3] - spikes[i][1]) + 20;
            
            // Special handling for different spike orientations:
            if (0 < i && i <4){  // Floor spikes (pointing up)
                if (i == 3){
                    width = width + 20;
                }
                else{
                    width = width + 50;
                }
                centerY = centerY + 10;
                StdDraw.picture(centerX, centerY, "Spikes.png", width, height,180.0);
            }
            if (i == 0){  // Left wall spikes (pointing right)
                width = width + 30;
                centerX = centerX + 13;
                StdDraw.picture(centerX, centerY, "Spikes.png", height, width,90.0);
            }
            if (i == 4){  // Right wall spikes (pointing left)
                width = width + 30;
                centerX = centerX - 13;
                height = height + 20;
                StdDraw.picture(centerX, centerY, "Spikes.png", height, width, -90.0);
            }
            if (i == 5 || i == 6){  // Ceiling spikes (pointing down)
                width = width + 15;
                centerY = centerY - 10;
                StdDraw.picture(centerX, centerY, "Spikes.png", width, height,0.0);
            }
        }
        
        // Draw door with opening animation if active
        if (!isDoorOpen) {
            // Draw closed door as green rectangle
            StdDraw.setPenColor(StdDraw.GREEN);
            StdDraw.filledRectangle(
                (door[0] + door[2]) / 2.0, 
                (door[1] + door[3]) / 2.0, 
                (door[2] - door[0]) / 2.0, 
                (door[3] - door[1]) / 2.0
            );
        } else if (isPlayingDoorAnimation) {
            // Calculate animation progress (0 to 1)
            double animationProgress = (double) doorAnimationStep / doorAnimationTotalSteps;

            // Calculate door height reduction based on progress
            double doorHeight = doorOriginal[3] - doorOriginal[1];
            double moveDistance = animationProgress * doorHeight;

            // Calculate new door dimensions (shrinking from top)
            double newDoorBottom = doorOriginal[1];
            double newDoorTop = doorOriginal[1] + doorHeight - moveDistance;

            // Draw the shrinking door if still visible
            if (newDoorTop > newDoorBottom) {
                StdDraw.setPenColor(StdDraw.GREEN);
                StdDraw.filledRectangle(
                    (door[0] + door[2]) / 2.0,  // X center stays same
                    (newDoorTop + newDoorBottom) / 2.0,  // Y center moves down
                    (door[2] - door[0]) / 2.0,  // Width stays same
                    (newDoorTop - newDoorBottom) / 2.0   // Height decreases
                );
            }

            // Advance animation frame
            doorAnimationStep++;

            // End animation when complete
            if (doorAnimationStep > doorAnimationTotalSteps) {
                isPlayingDoorAnimation = false;
            }
        }
    }
}