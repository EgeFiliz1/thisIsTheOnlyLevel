public class Player { // Define the Player class
    private double x; // Variable to store the player's X position
    private double y; // Variable to store the player's Y position
    private double width = 40; // Default width of the player
    private double height = 40; // Default height of the player
    private double velocityY = 0; // Variable to store the player's vertical velocity
    private boolean onGround = false; // Variable to check if the player is on the ground
    private boolean elephantRight = true; // Variable to check if the elephant is facing right

    // Constructor to initialize the player's position (x, y)
    public Player(double x, double y) {
        this.x = x; // Set the X position of the player
        this.y = y; // Set the Y position of the player
    }

    // Setter method to update the X position
    public void setX(double x) {
        this.x = x; // Set the new X position of the player
    }

    // Setter method to update the Y position
    public void setY(double y) {
        this.y = y; // Set the new Y position of the player
    }

    // Getter method to return the X position
    public double getX() {
        return x; // Return the X position of the player
    }

    // Getter method to return the Y position
    public double getY() {
        return y; // Return the Y position of the player
    }

    // Getter method to return the vertical velocity
    public double getVelocityY() {
        return velocityY; // Return the vertical velocity of the player
    }

    // Setter method to update the vertical velocity
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY; // Set the new vertical velocity of the player
    }

    // Getter method to return the width of the player
    public double getWidth() {
        return width; // Return the width of the player
    }

    // Getter method to return the height of the player
    public double getHeight() {
        return height; // Return the height of the player
    }

    // Getter method to check if the player is on the ground
    public boolean isOnGround() { 
        return onGround; // Return whether the player is on the ground
    }

    // Setter method to set whether the player is on the ground
    public void setOnGround(boolean onGround) { 
        this.onGround = onGround; // Set whether the player is on the ground
    }

    // Method to respawn the player at the given spawn point (spawnPoint is an array with x1, y1, x2, y2)
    public void respawn(int[] spawnPoint) {
        this.x = (spawnPoint[0] + spawnPoint[2]) / 2.0; // Set the X position to the center of spawn point
        this.y = (spawnPoint[1] + spawnPoint[3]) / 2.0; // Set the Y position to the center of spawn point
        this.velocityY = 0; // Reset the vertical velocity to 0
        this.onGround = false; // Set the player to not be on the ground
    }

    // Method to draw the player on the screen
    public void draw(){
        if (elephantRight){ // Check if the elephant is facing right
            StdDraw.picture(x, y, "ElephantRight.png", width / 2, height / 2); // Draw the elephant facing right
        }
        else{ // If the elephant is not facing right
            StdDraw.picture(x, y, "ElephantLeft.png", width / 2, height / 2); // Draw the elephant facing left
        }
    }

    // Getter method to check if the elephant is facing right
    public boolean getElephantRight(){
        return elephantRight; // Return whether the elephant is facing right
    }

    // Setter method to set the direction of the elephant (right or left)
    public void setElephantRight(boolean elephantRight){
        this.elephantRight = elephantRight; // Set the elephant's facing direction
    }

}
