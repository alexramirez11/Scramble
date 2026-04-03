import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * This object holds all the possible words to get for the scramble game from a user specified text file.
 * @author Alex Ramirez
 */
public class WordHolder {

    private ArrayList<String> wordList;
    private Scanner scan;
    private Random gen;
    private String[] prevWords = new String[2];
    private int ranNum = -1;
    
    /**
     * This contructor will create an ArrayList of words read from a specified file.
     * @param file - The name of the specific file to read from
     */
    public WordHolder(String file) {
        File wordFile = new File(file);
        wordList = new ArrayList<String>();
        try {
            scan = new Scanner(wordFile);
            while (scan.hasNextLine()) {
                wordList.add(scan.nextLine().toLowerCase());
            }
            scan.close();
        } catch (FileNotFoundException e) {
            System.err.println("ERROR: Program could not find file: " + file);
        }
        gen = new Random();
    }

    public ArrayList<String> getWordList() {
        return wordList;
    }

    /**
     * This method will generate a random word.
     */
    public void generateRandomWord(GameRules.Mode mode) {
        ranNum = gen.nextInt(wordList.size());
        if (mode == GameRules.Mode.HARD) {
            Boolean isHard = false;
            while (!isHard) {
                String check = wordList.get(ranNum);
                if (check.length() < 4) {
                    ranNum = gen.nextInt(wordList.size());
                } else {
                    isHard = true;
                }
            }
        }
        if (mode == GameRules.Mode.EXPERT) {
            Boolean isNightmare = false;
            String check = "";
            while (!isNightmare) {
                check = wordList.get(ranNum);
                if (check.length() < 8) {
                    ranNum = gen.nextInt(wordList.size());
                } else {
                    isNightmare = true;
                }
            }
        }
        if (prevWords[0] == null) {
            prevWords[0] = wordList.get(ranNum);
        } else if (prevWords[1] == null) {
            prevWords[1] = wordList.get(ranNum);
        } else {
            prevWords[0] = prevWords[1];
            prevWords[1] = wordList.get(ranNum);
            while (prevWords[1].compareTo(prevWords[0]) == 0) {
                ranNum = gen.nextInt(wordList.size());
                prevWords[1] = wordList.get(ranNum);
            }
        }
    }

    /**
     * This method will give the last word generated from the call to the WordHolder.generateRandomWord() method.
     * @return A random word. Returns null if the WordHolder.generateRandomWord() method has not been called first
     */
    public String getRandomWord() {
        String word = "";

        if (prevWords[0] != null && prevWords[1] == null) {
            word = prevWords[0];
        } else if (prevWords[1] != null) {
            word = prevWords[1];
        } else {
            return null;
        }
        return word;
    }

    /**
     * This method will give the second to last word generated from the call to the WordHolder.generateRandomWord() method.
     * @return A random word. Returns null if the WordHolder.generateRandomWord() method has not been called twice
     */
    public String getPreviousRandomWord() {
        String word = "";
        if (prevWords[1] != null) {
            word = prevWords[0];
        } else {
            return null;
        }

        return word;
    }

    /**
     * This method will give the index of the word randomly selected from the list of words.
     * @return A positive integer index. Returns negative one if the WordHolder.generateRandomWord() method has not been called
     */
    public int getRandomNumber() {
        return ranNum;
    }
}
