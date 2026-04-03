import java.io.File;
import java.util.LinkedList;

import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

public class BackgroundManager {

    private LinkedList<Background> bgList;
    private LinkedList<Background> menuList;
    
    public BackgroundManager() {
        bgList = new LinkedList<>();
        menuList = new LinkedList<>();
    }

    private Background createBG(String imgUrl) {
        Image image = new Image(imgUrl);
        BackgroundImage bgImage = new BackgroundImage(image, BackgroundRepeat.REPEAT, BackgroundRepeat.REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT);
        Background bg = new Background(bgImage);
        return bg;
    }

    /**
     * This method creates an array of backgrounds. All the images in the
     * images_for_expert directory have been numbered to be ordered.
     * @return An array of backgrounds. If the images_for_expert directory
     *         is not found, the program will terminate with an exit status
     *         of 1.
     */
    public Background[] createPathForExpert() {
        File dir = new File("images_for_expert");
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            for (File f : files) {
                String img = "images_for_expert/" + f.getName();
                try {
                    bgList.add(createBG(img));
                } catch (IllegalArgumentException exception) {
                    System.out.println(img);
                }
                // bgList.add(createBG(img));
            }
        }
        return convertToArray(bgList);
    }

    /**
     * This method creates an array of backgrounds. Scramble_BG.png is at index 0.
     * Scramble_GameOver.png is at index 1. Settings_BG.png is at index 2.
     * @return An array of backgrounds. If the menu_images directory is not found, the
     *         program will terminate with an exit status of 1.
     */
    public Background[] createMenuBackgrounds() {
        File dir = new File("menu_images");
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            for (File f : files) {
                String img = "menu_images/" + f.getName();
                menuList.add(createBG(img));
            }
        }
        return convertToArray(menuList);
    }

    /**
     * This method converts a given LinkedList<Background> into a background array.
     * @param list A LinkedList<Background> to be converted
     * @return A background array containing all of the contents of the list
     */
    private Background[] convertToArray(LinkedList<Background> list) {
        if (list.isEmpty()) {
            System.err.println("Could not find directory or list for backgrounds");
            System.exit(1);
        }
        Background[] bgArray = new Background[list.size()];
        for (int i = 0; i < list.size(); i++) {
            bgArray[i] = list.get(i);
        }
        return bgArray;
    }
}
