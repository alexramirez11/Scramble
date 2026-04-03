import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;
import java.util.Scanner;

/**
 * This class is an object that reads and keeps track of all of the scores made in the scramble game. 
 * @author Alex Ramirez
 */
public class ScoreReader {

    private Scanner scan;
    private LinkedList<String[]> list;
    
    public ScoreReader() {
        try {
            list = new LinkedList<>();
            scan = new Scanner(new File("txt_files/Scores.txt"));
            while(scan.hasNextLine()) {
                list.add(scan.nextLine().split(":"));
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * This method gives the list of scores read from the Scores.txt file.
     * @return A two-dimensional String array that holds all entries in the Scores.txt file. It is 2D because each entry
     *         holds a name, and score number
     */
    public String[][] getList() {
        String[][] listCopy = new String[list.size()][2];
        list.sort(new ScoreComparater());
        for (int i = 0; i < list.size(); i++) {
            listCopy[i][0] = list.get(i)[0];
            listCopy[i][1] = list.get(i)[1];
        }
        return listCopy;
    }
 
    /**
     * This method prints all of the read entries from the Scores.txt file to the standard output stream.
     */
    public void toStandardOutput() {
        for (String[] st : list) {
            System.out.println(st[0] + ":" + st[1] + "\n");
        }
    }

    /**
     * This method adds a new score to the Scores.txt file.
     * @param so A ScoreObj object representing the new score.
     */
    public void addToScores(ScoreObj so) {
        String[] newScoreObj = so.getReadable();
        int dupCount = 0;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i)[0].compareToIgnoreCase(newScoreObj[0]) == 0) {
                list.get(i)[0] = newScoreObj[0];
                list.get(i)[1] = newScoreObj[1];
                dupCount++;
            }
        }
        if (dupCount == 0) {
            list.add(newScoreObj);
        }
    }

    /**
     * This method is used to clear the Scores.txt file, so that any newly added scores can be added, sorted,
     * and written to the text file. 
     * @param fw - A FileWriter object needed to modify the Scores.txt file.
     */
    public void clearFile(FileWriter fw) {
        while(scan.hasNextLine()) {
            try {
                fw.write("");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
