import javafx.application.Application;
import javafx.stage.Stage;

public class Scramble extends Application {

    public void start(Stage mainStage) throws Exception {
        mainStage.setTitle("Alex's Scramble!");
        mainStage.setScene(ScrambleScene.initScramble());
        mainStage.setResizable(false);
        mainStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}