import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;

/**
 * This class is an object that scrambles words given as strings. 
 * @author Alex Ramirez
 */
public class Scrambler {

    private Boolean isDebugging, printHandledWords, printAllWords;
    private int numWords = 0;
    private LinkedList<String> handledResults;
    private LinkedList<String> allWordsResults;
    
    /**
     * This constructor creates an instance of a Scrambler object. 
     * @param isDebugging - Boolean flag to specify if this object should run its test method for debugging.
     * @param printHandledWords - Boolean flag to specify if only the words handled by the reverseWord() method should be printed when debugging.
     *                            This flag is only used if the isDebugging flag is true.
     * @param printAllWordsAndStatus - Boolean flag to specify if all words and their status on if they were scrambled correctly, should be
     *                                 printed when debugging. This flag is only used if the isDebugging flag is true.
     * @param numWordsForDebug - This integer parameter is used to specify how many words should be ran through the test method for debugging.
     *                           This parameter is only used if the isDebugging flag is true.
     */
    public Scrambler(Boolean isDebugging, Boolean printHandledWords, Boolean printAllWordsAndStatus, int numWordsForDebug) {
        this.numWords = numWordsForDebug;
        this.isDebugging = isDebugging;
        this.printHandledWords = printHandledWords;
        this.printAllWords = printAllWordsAndStatus;
        if (isDebugging) {
            handledResults = new LinkedList<>();
            allWordsResults = new LinkedList<>();
            runDebuggingTest();
        }
    }

    public String reverseWord(String word) {
        String[] split = word.split("");
        String newWord = "";
        for (int i = word.length() - 1; i > -1; i--) {
            newWord += split[i];
        }
        return newWord;
    }

    private Boolean isIdentical(String str1, String str2) {
        if (str1.compareToIgnoreCase(str2) == 0) {
            return true;
        } else {
            return false;
        }
    }

    private void runFailingTest() {
        String str1 = "Tomorrow", str2 = "Tomorrww";
        System.out.println("\n\n---------------This word should fail-----------------");
        System.out.println(str1 + " ---> " + str2 + "\n-------- Word Jumbled Correctly?: " + (isSameWord(str1, str2) + "").toUpperCase() + "\n");
        System.out.println("-----------------------------------------------------");
    }

    private boolean isSameWord(String word, String jumWord) {
        String[] normStr = word.split("");
        String[] jumStr = jumWord.split("");
        LinkedList<String> normStrList = new LinkedList<>();
        LinkedList<String> jumStrList = new LinkedList<>();
    
        for (int i = 0; i < word.length(); i++) {
            normStrList.add(normStr[i]);
            jumStrList.add(jumStr[i]);
        }
        normStrList.sort(new StrComparator());
        jumStrList.sort(new StrComparator());

        Iterator<String> iterNorm = normStrList.iterator();
        Iterator<String> iterJum = jumStrList.iterator();
        int dupCount = 0;
        while (iterNorm.hasNext()) {
            String s1 = iterNorm.next();
            String s2 = iterJum.next();
            if (s1.compareToIgnoreCase(s2) == 0) {
                dupCount++;
            } else {
                continue;
            }
        }

        if (dupCount != word.length()) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * This method takes in a word and scrambles it. The scrambling relies on randomness, so it will not scramble the same
     * word the same way everytime on words that have more than three letters. The scrambling algorithm also ensures the
     * given word is never not scrambled, unless the given word only has one letter.
     * @param word - The word that needs will be scrambled
     * @return A string of the word given, but scrambled
     */
    public String scramble(String word) {

        if (word.length() == 1) {
            return word;
        }

        if (word.length() == 2) {
            String[] split = word.split("");
            return split[1] + split[0];
        } else if (word.length() == 3) {
            String[] splitStr = word.split("");
            return splitStr[1] + splitStr[2] + splitStr[0];
        }

        String[] str = word.split("");
        String[] jumbled = new String[word.length()];
        String retStr = "";
        Random ran = new Random();

        int i = 0;
        while (i < jumbled.length) {
            int num = ran.nextInt(jumbled.length);
            if (jumbled[num] != null) {
                continue;
            } else {
                jumbled[num] = str[i];
                i++;
            }
        }

        String temp = jumbled[(jumbled.length - 1) / 2];
        jumbled[(jumbled.length - 1) / 2] = jumbled[jumbled.length - 1];
        jumbled[jumbled.length - 1] = temp;
        
        for (String s : jumbled) {
            retStr += s;
        }
        if (isIdentical(retStr, word)) {
            retStr = reverseWord(retStr);
        }

        return retStr;
    }

    private void runDebuggingTest() {
        if (this.numWords < 1) {
            return;
        }
        
        WordHolder wh = new WordHolder("txt_files/WordList.txt");

        System.out.println("Word ---> Jumbled Version");
        int correctCount = 0;
        int identicalCount = 0;
        

        for (int i = 0; i < this.numWords; i++) {
            wh.generateRandomWord(GameRules.Mode.NORMAL);
            String word = wh.getRandomWord();
            String jumWord = scramble(word);

            Boolean isCorrect = isSameWord(word, jumWord);
            Boolean isIdentical = isIdentical(word, jumWord);

            if (isIdentical) {
                jumWord = reverseWord(word);
                if (this.printHandledWords) {
                    handledResults.add(word + " ---> " + jumWord);
                }
            }

            if (printAllWords) {
                allWordsResults.add(word + " ---> " + jumWord + "\n-------- Word Jumbled Correctly?: " + (isCorrect + "").toUpperCase() + "\n");
            }
            
            if (!isCorrect) {
                System.err.println("This word is not scrambled correctly");
                System.exit(1);
            }
            if (isCorrect) {
                correctCount++;
            }
            if (isIdentical(word, jumWord)) {
                identicalCount++;
            }
        }

        if (printHandledWords) {
            printHandled();
            System.out.println("\n");
        }
        if (printAllWords) {
            printAllResults();
        }

        System.out.println((correctCount - identicalCount) + " out of " + this.numWords + " words jumbled corrrectly");
        System.out.println(identicalCount + " of these words are one-letter words and cannot be scrambled.");
        runFailingTest();
    }

    private void printHandled() {
        System.out.println("-------------Handled Words and One letter Words-------------");
        for (String s : handledResults) {
            System.out.println(s);
        }
    }

    private void printAllResults() {
        System.out.println("-------------All Words and Their Scrambled Status-------------");
        for (String s : allWordsResults) {
            System.out.println(s);
        }
    }

    public String toString() {
        String str = "Constructor Info\n";
        str += "isDebugging: " + (this.isDebugging + "").toUpperCase() + "\n";
        str += "printHandledWords: " + (this.printHandledWords + "").toUpperCase() + "\n";
        str += "printAllWordsAndStatus: " + (this.printAllWords + "").toUpperCase() + "\n";
        str += "numWordsForDebug: " + this.numWords;
        return str;
    }
}