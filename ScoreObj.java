/**
 * This class is an object that holds the player's score.
 * @author Alex Ramirez
 */
public class ScoreObj {

    private String name;
    private int score;
    
    /**
     * This constructor creates a new ScoreObj with the given name and score.
     * @param name - A String with the player's name
     * @param score - An integer with the player's score
     */
    public ScoreObj(String name, int score) {
        this.name = name.trim();
        this.score = score;
    }

    public int getScore() {
        return this.score;
    }

    public String getName() {
        return this.name;
    }

    /**
     * This method converts the player's name and score into on String array with a length of 2.
     * @return A string array. The first index of the array holds the player's name, and the second index holds the player's score
     */
    public String[] getReadable() {
        return (this.name + ":" + this.score).split(":");
    }
}
