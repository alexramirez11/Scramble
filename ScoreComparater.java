import java.util.Comparator;

/**
 * This class is a comparator for scores, given as String arrays. This is to be used in the java built-in List.sort() method.
 * @author Alex Ramirez
 */
public class ScoreComparater implements Comparator<String[]>{

    @Override
    public int compare(String[] o1, String[] o2) {
        Integer firstScore = Integer.parseInt(o1[1]);
        Integer secondScore = Integer.parseInt(o2[1]);

        return firstScore.compareTo(secondScore) * (-1);
    }
    
}
