import java.util.LinkedList;

/**
 * This class is an object that holds all of the words the player does not unscramble in the scramble game.
 * @author Alex Ramirez
 */
public class MissedWordHolder {

    private LinkedList<String> jumbledWords, words;
    private String[] jw, wn;
    
    public MissedWordHolder() {
        jumbledWords = new LinkedList<>();
        words = new LinkedList<>();
        jw = wn = null;
    }

    /**
     * This method is used to insert the missed word and its scrambled version into the MissedWordHolder.
     * @param jumbledWord The scrambled word
     * @param wordNormal The word, but not scrambled
     */
    public void insertPair(String jumbledWord, String wordNormal) {
        jumbledWords.add(jumbledWord);
        words.add(wordNormal);
    }

    /**
     * This method returns the scrambled version of all of the missed words. 
     * NOTE: This method should only be called after calling the MissedWordHolder.transferToRetrievables() method. 
     * @return An array of Strings that are the words, but scrambled. This method will return null if
     * MissedWordHolder.transferToRetrievables() is not called first
     */
    public String[] getMissedJumbled() {
        return jw;
    }

    /**
     * This method returns all of the missed words. 
     * NOTE: This method should only be called after calling the MissedWordHolder.transferToRetrievables() method. 
     * @return An array of Strings that are the words, unscrambled. This method will return null if
     * MissedWordHolder.transferToRetrievables() is not called first
     */
    public String[] getMissedNormal() {
        return wn;
    }

    /**
     * This method prepares two string arrays, one holding all of the missed words and the other holding those word's scrambled version.
     * This method itself does not return anything. To access the arrays, call the MissedWordHolder.getMissedJumbled() and
     * MissedWordHolder.getMissedNormal() methods. 
     */
    public void transferToRetrievables() {
        jw = new String[jumbledWords.size()];
        wn = new String[words.size()];

        for (int i = 0; i < jumbledWords.size(); i++) {
            jw[i] = jumbledWords.get(i);
            wn[i] = words.get(i);
        }
    }

    /**
     * This method deletes all entries in the MissedWordHolder and the two retrievable string arrays.
     */
    public void clearAllMissedWords() {
        for (int i = jumbledWords.size() - 1; i >= 0; i--) {
            jumbledWords.removeLast();
            words.removeLast();
        }
        jw = null;
        wn = null;
    }
}
