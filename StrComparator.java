import java.util.Comparator;

/**
 * This class is a comparator for strings. This is to be used for the java built-in List.sort() method. 
 */
public class StrComparator implements Comparator<String>{
    
    @Override
        public int compare(String o1, String o2) {
            return o1.compareToIgnoreCase(o2);
        }
}
