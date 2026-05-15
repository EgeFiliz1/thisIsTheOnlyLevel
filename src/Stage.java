import java.awt.Color; // Import the Color class to handle color operations
import java.util.Random; // Import the Random class to generate random values

public class Stage { // Define the Stage class
    private int stageNumber; // Variable to store the stage number
    private double gravity; // Variable to store the gravity value
    private double velocityX; // Variable to store the X velocity
    private double velocityY; // Variable to store the Y velocity
    private int rightCode; // Variable to store the key code for the right direction
    private int leftCode; // Variable to store the key code for the left direction
    private int upCode; // Variable to store the key code for the up direction
    private String clue; // Variable to store the clue text
    private String help; // Variable to store the help text
    private Color color; // Variable to store the color of the stage

    // Constructor to initialize all properties of the Stage object
    public Stage(double gravity, double velocityX, double velocityY, int stageNumber,
                 int rightCode, int leftCode, int upCode, String clue, String help) {
        this.gravity = gravity; // Initialize gravity with the given value
        this.velocityX = velocityX; // Initialize X velocity with the given value
        this.velocityY = velocityY; // Initialize Y velocity with the given value
        this.stageNumber = stageNumber; // Initialize stage number with the given value
        this.rightCode = rightCode; // Initialize right key code with the given value
        this.leftCode = leftCode; // Initialize left key code with the given value
        this.upCode = upCode; // Initialize up key code with the given value
        this.clue = clue; // Initialize clue with the given text
        this.help = help; // Initialize help with the given text
        this.color = generateRandomColor(); // Set the stage color to a randomly generated color
    }

    // Method to generate a random color
    private Color generateRandomColor() {
        Random rand = new Random(); // Create a new Random object
        return new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256)); // Return a random color using random RGB values
    }

    // Getter method to return the stage number
    public int getStageNumber() {
        return stageNumber; // Return the stage number
    }

    // Getter method to return the gravity value
    public double getGravity() {
        return gravity; // Return the gravity value
    }

    // Getter method to return the X velocity
    public double getVelocityX() {
        return velocityX; // Return the X velocity
    }

    // Getter method to return the Y velocity
    public double getVelocityY() {
        return velocityY; // Return the Y velocity
    }

    // Getter method to return the key codes as an array
    public int[] getKeyCodes() {
        return new int[]{rightCode, leftCode, upCode}; // Return the key codes as an array
    }

    // Getter method to return the clue text
    public String getClue() {
        return clue; // Return the clue text
    }

    // Getter method to return the help text
    public String getHelp() {
        return help; // Return the help text
    }

    // Getter method to return the color of the stage
    public Color getColor() {
        return color; // Return the color of the stage
    }
}
