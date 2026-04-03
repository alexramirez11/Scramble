/**
 * This class is an object that holds all of the rules for the scramble game.
 * @author Alex Ramirez
 */
public class GameRules {

    public enum Mode {EASY, NORMAL, HARD, EXPERT};

    private String modeString;
    private int seconds;
    private int attempts;
    private int unscrambledNeeded;
    private int attemmptsEarned;
    private GameRules.Mode mode;
    
    public GameRules(Mode mode) {
        this.mode = mode;

        switch (mode) {
            case EASY:
                modeString = "Easy";
                seconds = 30;
                attempts = 5;
                unscrambledNeeded = 10;
                attemmptsEarned = 5;
                break;
            case NORMAL:
                modeString = "Normal";
                seconds = 20;
                attempts = 3;
                unscrambledNeeded = 5;
                attemmptsEarned = 1;
                break;
            case HARD:
                modeString = "Hard";
                seconds = 20;
                attempts = 3;
                unscrambledNeeded = 10;
                attemmptsEarned = 1;
                break;
            case EXPERT:
                modeString = "Expert";
                seconds = 15;
                attempts = 3;
                unscrambledNeeded = 5;
                attemmptsEarned = 1;
                break;
            default:
                modeString = "Normal";
                seconds = 20;
                attempts = 3;
                unscrambledNeeded = 5;
                attemmptsEarned = 1;
                break;
        }
    }

    public String getMode() {
        return modeString;
    }

    public GameRules.Mode getModeEnum() {
        return this.mode;
    }

    public int getSeconds() {
        return seconds;
    }

    public int getAttempts() {
        return attempts;
    }

    public int getNeeded() {
        return unscrambledNeeded;
    }

    public int getEarned() {
        return attemmptsEarned;
    }

    public String toString() {
        String str = "Mode: " + modeString + "\n";
        str += "Seconds on Timer: " + getSeconds() + "\n";
        str += "Starting Attempts: " + getAttempts() + "\n";
        str += "Unscrambled needed to earn attempts: " + getNeeded() + "\n";
        str += "Attempts earned from meeting unscrambled goal: " + getEarned();

        return str;
    }
}