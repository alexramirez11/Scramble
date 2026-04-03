import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;

/**
 * This class handles all of the game logic and visuals of the scramble game.
 * This class extends the Scene class.
 * @author Alex Ramirez
 */
public class ScrambleScene extends Scene {
    private final double FONT_SIZE = 60.0;
    private final Label EMPTY_SPACE = new Label();

    private static Group root;
    private static ColorChanger ch = new ColorChanger();
    private BackgroundManager bgManager = new BackgroundManager();
    private WordHolder wh = new WordHolder("txt_files/WordList.txt");
    private MissedWordHolder missedWordHolder = new MissedWordHolder();
    private ScoreReader sr;
    private Scrambler scrambler = new Scrambler(false, false, false, 0);
    private GameRules rules;
    private Label startMes, displayWord, attempts, wordsUnscrambled, gameOver, lostWord, timerLabel, inGameMode, diffExplain;
    private Button start, tryAgain, quit, saveScore, scores, missedWords, giveUp, easy, normal, hard, expert/*, debug*/;
    private VBox startBox, gameBox, endBox;
    private int attemptCount, wordsUnscrambledCount, timeCount, expertBGCount;
    private TextField input;
    private String randomWord, jumbled;
    private HBox endOptions;
    private ScheduledExecutorService service = Executors.newScheduledThreadPool(1, new DaemonThreadFactory());
    private ScheduledFuture<?> future;
    private Runnable task;
    private boolean isCorrect = false;
    private Background[] menuBackgrounds, expertBackgrounds;

    /**
     * This method creates the scramble game and shows the game's start menu.
     * @return A scene to be used in the start method of this program's main method
     */
    public static Scene initScramble() {
        root = new Group();
        return new ScrambleScene(root);
    }

    /**
     * This constructor creates a window for the scrambe game to appear in, as well as creates the scramble game and shows the start menu.
     * @param root - A Group variable to hold everything
     */
    private ScrambleScene(Group root) {

        super(root, Screen.getPrimary().getBounds().getWidth() - (Screen.getPrimary().getBounds().getWidth() / 4),
            Screen.getPrimary().getBounds().getHeight() - (Screen.getPrimary().getBounds().getHeight() / 5), ch.getSpecificColor(0));

        this.getStylesheets().add("style.css");

        menuBackgrounds = bgManager.createMenuBackgrounds();
        expertBackgrounds = bgManager.createPathForExpert();
        expertBGCount = 0;

        initStartMenu();
    }

    /**
     * This helper method creates and displays the start menu for the game.
     */
    private void initStartMenu() {
        sr = new ScoreReader();
        startMes = new Label("Welcome to Scramble!");
        startMes.setFont(new Font(FONT_SIZE));
        startMes.setPrefSize(700, 200);
        startMes.setId("start");
        startMes.setAlignment(Pos.CENTER);
        start = new Button("Play");
        start.setPrefSize(200, 100);
        start.setFont(new Font(30));
        start.setAlignment(Pos.CENTER);
        start.setOnAction(this::processStartSettings);

        scores = new Button("Scores");
        scores.setFont(new Font(30));
        scores.setPrefSize(200, 100);
        scores.setAlignment(Pos.CENTER);
        scores.setOnAction(this::processLoadScores);

        quit = new Button("Exit");
        quit.setPrefSize(200, 100);
        quit.setFont(new Font(30));
        quit.setAlignment(Pos.CENTER);
        quit.setOnAction(this::processQuit);

        startBox = new VBox(startMes, EMPTY_SPACE, start, scores, quit);
        startBox.setSpacing(10);
        startBox.setPrefSize(getWidth(), getHeight());
        startBox.setAlignment(Pos.CENTER);
        startBox.setBackground(menuBackgrounds[0]);

        rules = new GameRules(GameRules.Mode.NORMAL);

        attemptCount = rules.getAttempts();

        wordsUnscrambledCount = 0;

        root.getChildren().add(startBox);
    }

    /**
     * This helper method creates and displays the screen where the scramble gameplay actually happens. 
     * This method handles almost all of the game's logic.
     */
    private void startGame() {
        wh.generateRandomWord(rules.getModeEnum());
        ch.generateRandomColor();
        input = new TextField();
        randomWord = wh.getRandomWord();

        inGameMode = new Label("Difficulty: " + rules.getMode());
        inGameMode.setAlignment(Pos.CENTER);
        inGameMode.setPrefSize(150, 130);
        inGameMode.setFont(new Font(18));
        inGameMode.setStyle("-fx-background-color: red");
        inGameMode.setTextFill(ch.getSpecificColor(10));
        inGameMode.setBorder(new Border(new BorderStroke(ch.getSpecificColor(4), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
        
        if (wordsUnscrambledCount % rules.getNeeded() == 0 && wordsUnscrambledCount != 0 && isCorrect) {
            attemptCount = attemptCount + rules.getEarned();
            isCorrect = false;
        }

        timeCount = rules.getSeconds();
        timerLabel = new Label(timeCount + " SECONDS LEFT!");
        timerLabel.setPrefSize(600, 100);
        timerLabel.setFont(new Font(FONT_SIZE));
        timerLabel.setAlignment(Pos.CENTER);
        timerLabel.setTextFill(ch.getSpecificColor(10));
        timerLabel.setStyle("-fx-background-color: red");
        timerLabel.setBorder(new Border(new BorderStroke(ch.getSpecificColor(4), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));

        jumbled = scrambler.scramble(randomWord);
        displayWord = new Label(jumbled);
        displayWord.setPrefSize(900, 200);
        displayWord.setFont(new Font(FONT_SIZE));
        displayWord.setAlignment(Pos.CENTER);
        displayWord.setTextFill(ch.getSpecificColor(10));

        input.setMaxSize(500, 300);
        input.setFont(new Font(FONT_SIZE));
        input.setAlignment(Pos.CENTER);
        input.setOnAction(this::processWordEnter);
        
        attempts = new Label("Attempts: " + attemptCount);
        attempts.setPrefSize(900, 200);
        attempts.setFont(new Font(FONT_SIZE - 20.0));
        attempts.setAlignment(Pos.CENTER);
        attempts.setTextFill(ch.getSpecificColor(10));

        wordsUnscrambled = new Label("Words Unscrambled: " + wordsUnscrambledCount);
        wordsUnscrambled.setPrefSize(900, 200);
        wordsUnscrambled.setFont(new Font(FONT_SIZE - 20.0));
        wordsUnscrambled.setAlignment(Pos.CENTER);
        wordsUnscrambled.setTextFill(ch.getSpecificColor(10));

        this.setFill(ch.getRandomColor(wordsUnscrambledCount));

        if (rules.getMode().compareToIgnoreCase("expert") == 0) {
            if (expertBGCount == 0 || expertBGCount == 9 || expertBGCount == 11 || expertBGCount == 12 || expertBGCount == 13) {
                displayWord.setTextFill(ch.getSpecificColor(3));
                attempts.setTextFill(ch.getSpecificColor(3));
                wordsUnscrambled.setTextFill(ch.getSpecificColor(3));
            } else {
                displayWord.setTextFill(ch.getSpecificColor(10));
                attempts.setTextFill(ch.getSpecificColor(10));
                wordsUnscrambled.setTextFill(ch.getSpecificColor(10));
            }
        } else {
            if (ch.getRanColNum() >= 8) {
                displayWord.setTextFill(ch.getSpecificColor(4));
                attempts.setTextFill(ch.getSpecificColor(4));
                wordsUnscrambled.setTextFill(ch.getSpecificColor(4));
            
            } else {
                displayWord.setTextFill(ch.getSpecificColor(10));
                attempts.setTextFill(ch.getSpecificColor(10));
                wordsUnscrambled.setTextFill(ch.getSpecificColor(10));
            }
        }

        task = () -> {
            if (Thread.currentThread().isInterrupted()) {
                return;
            } 
            long startTime = System.currentTimeMillis() / 1000;
            long endTime = System.currentTimeMillis() / 1000;
            if (timeCount != rules.getSeconds()) {
                timeCount = rules.getSeconds();
                Platform.runLater(() -> timerLabel.setText(timeCount + " SECONDS LEFT!"));
            }
            while (timeCount > 0) {
                if (isCorrect) {
                    isCorrect = false;
                    return;
                }
                if (attemptCount <= 0) {
                    return;
                }
                while ((endTime - startTime) != 1) {
                    endTime = System.currentTimeMillis() / 1000;
                }
                timeCount--;
                Platform.runLater(() -> timerLabel.setText(timeCount + " SECONDS LEFT!"));
                startTime = System.currentTimeMillis() / 1000;
                endTime = System.currentTimeMillis() / 1000;
            }
            Platform.runLater(() -> checkTime());
        };

        future = service.schedule(task, 0, TimeUnit.SECONDS);

        HBox infoBox = new HBox(inGameMode);

        giveUp = new Button("Give Up");
        giveUp.setFont(new Font(20));
        giveUp.setAlignment(Pos.TOP_RIGHT);
        giveUp.setOnAction(this::processGiveUp);

        /*debug = new Button("debug");
        debug.setAlignment(Pos.CENTER);
        debug.setOnAction(this::processDebug);*/

        gameBox = new VBox(infoBox, displayWord, input, attempts, wordsUnscrambled, giveUp, new Label(), timerLabel, EMPTY_SPACE/*, debug*/);
        gameBox.setPrefSize(getWidth(), getHeight());
        if (rules.getMode().compareToIgnoreCase("expert") == 0) {
            gameBox.setBackground(expertBackgrounds[expertBGCount]);
        }
        gameBox.setAlignment(Pos.CENTER);
        root.getChildren().add(gameBox);

    }

    /*private void processDebug(ActionEvent event) {
        future.cancel(true);
            if (rules.getMode().compareToIgnoreCase("expert") == 0) {
                expertBGCount++;
                if (expertBGCount == expertBackgrounds.length) {
                    expertBGCount = 0;
                }
            }
            wordsUnscrambledCount++;
            isCorrect = true;
            nextRoundSwap();
    }*/

    /**
     * This helper method checks the time of the timeCount variable and handles all the logic for when the time runs out.
     */
    private void checkTime() {
        if (timeCount <= 0  && attemptCount <= 1) {
            missedWordHolder.insertPair(jumbled, randomWord);
            resetAll("YOU RAN OUT OF TIME\nYou lost on the word: " + randomWord);
        } else if (timeCount <= 0 && attemptCount > 1) {
            processReturn();
            nextRoundSwap();
        }
    }

    /**
     * This method displays the difficulty selection screen and handles all of the logic needed to change the game's rules
     * according to the difficulty the player chooses. 
     */
    private void processSettings() {
        Label lbl = new Label("Select The Game's Difficulty:");
        lbl.setFont(new Font(FONT_SIZE));
        lbl.setPrefSize(getWidth(), 200);
        lbl.setId("start");
        lbl.setAlignment(Pos.CENTER);

        diffExplain = new Label("");
        diffExplain.setTextAlignment(TextAlignment.JUSTIFY);
        diffExplain.setTextFill(ch.getSpecificColor(10));
        diffExplain.setFont(new Font(25));
        diffExplain.setPrefSize(getWidth(), 250);
        diffExplain.setAlignment(Pos.CENTER);

        easy = new Button("Easy");
        easy.setFont(new Font(FONT_SIZE));
        easy.setAlignment(Pos.CENTER);
        easy.setOnAction(this::processStartEasy);
        easy.hoverProperty().addListener((event) -> {diffExplain.setText(getEasyInfo());});

        normal = new Button("Normal");
        normal.setFont(new Font(FONT_SIZE));
        normal.setAlignment(Pos.CENTER);
        normal.setOnAction(this::processStartNormal);
        normal.hoverProperty().addListener((event) -> {diffExplain.setText(getNormInfo());});

        hard = new Button("Hard");
        hard.setFont(new Font(FONT_SIZE));
        hard.setAlignment(Pos.CENTER);
        hard.setOnAction(this::processStartHard);
        hard.hoverProperty().addListener((event) -> {diffExplain.setText(getHardInfo());});

        expert = new Button("Expert");
        expert.setFont(new Font(FONT_SIZE));
        expert.setAlignment(Pos.CENTER);
        expert.setOnAction(this::processStartExpert);
        expert.hoverProperty().addListener((event) -> {diffExplain.setText(getExpertInfo());});

        HBox diffBox = new HBox(easy, normal, hard, expert);
        diffBox.setAlignment(Pos.CENTER);
        diffBox.setPrefSize(getWidth(), 300);
        diffBox.setSpacing(20);

        VBox setBox = new VBox(lbl, diffBox, diffExplain);
        setBox.setAlignment(Pos.CENTER);
        setBox.setPrefSize(getWidth(), getHeight());
        setBox.setBackground(menuBackgrounds[2]);
        root.getChildren().clear();
        root.getChildren().add(setBox);
    }

    private void processStartSettings(ActionEvent event) {
        root.getChildren().clear();
        processSettings();
    }

    private void processStartEasy(ActionEvent event) {
        root.getChildren().clear();
        rules = new GameRules(GameRules.Mode.EASY);
        startGame();
    }

    private void processStartNormal(ActionEvent event) {
        root.getChildren().clear();
        rules = new GameRules(GameRules.Mode.NORMAL);
        startGame();
    }

    private void processStartHard(ActionEvent event) {
        root.getChildren().clear();
        rules = new GameRules(GameRules.Mode.HARD);
        startGame();
    }

    private void processStartExpert(ActionEvent event) {
        root.getChildren().clear();
        rules = new GameRules(GameRules.Mode.EXPERT);
        startGame();
    }

    /**
     * This helper method swaps the screen to display the next round.
     */
    private void nextRoundSwap(){
        // future.cancel(true);
        root.getChildren().remove(0, 1);
        startGame();
    }

    private void processWordEnter(ActionEvent event) {
        processReturn();
    }

    /**
     * This helper method handles the game's logic for the guess the user submits. This method handles both cases
     * where the user's guess is either wrong or right. This method also handles most of the logic for when the
     * user is out of attempts.
     */
    private void processReturn() {
        future.cancel(true);
        String guess = input.getText();
        

        if (guess.compareToIgnoreCase(randomWord) != 0) {
            attemptCount--;
            if (attemptCount < 1) {
                missedWordHolder.insertPair(jumbled, randomWord);
                resetAll("You lost on the word: " + randomWord);
            } else {
                if (timeCount <= 0) {
                    missedWordHolder.insertPair(jumbled, randomWord);
                }
                attempts.setText("Attempts: " + attemptCount);
                input.clear();
            }
        } else {  
            if (rules.getMode().compareToIgnoreCase("expert") == 0) {
                expertBGCount++;
                if (expertBGCount == expertBackgrounds.length) {
                    expertBGCount = 0;
                }
            }
            wordsUnscrambledCount++;
            isCorrect = true;
            nextRoundSwap();
        }
    }

    /**
     * This method completely stops the entire game and displays the game over screen.
     * @param lossReason - A string detailing the reason why a game over has occured
     */
    private void resetAll(String lossReason) {
        root.getChildren().remove(0, 1);
        expertBGCount = 0;
        gameOver = new Label("You Lost");
        gameOver.setId("end");
        gameOver.setPrefSize(900, 150);
        gameOver.setFont(new Font(FONT_SIZE + 20.0));
        gameOver.setAlignment(Pos.CENTER);
        gameOver.setTextFill(ch.getSpecificColor(10));

        lostWord = new Label(lossReason);
        lostWord.setId("end");
        lostWord.setPrefSize(900, 150);
        lostWord.setFont(new Font(40));
        lostWord.setAlignment(Pos.CENTER);
        lostWord.setTextFill(ch.getSpecificColor(10));

        tryAgain = new Button("Start Menu");
        tryAgain.setPrefSize(200, 150);
        tryAgain.setFont(new Font(30));
        tryAgain.setAlignment(Pos.CENTER);
        tryAgain.setOnAction(this::processAgain);

        missedWords = new Button("  See\nMissed\nWords");
        missedWords.setPrefSize(200, 150);
        missedWords.setFont(new Font(30));
        missedWords.setAlignment(Pos.CENTER);
        missedWords.setOnAction(this::processMissedWords);

        saveScore = new Button("Save Score");
        saveScore.setPrefSize(200, 150);
        saveScore.setFont(new Font(30));
        saveScore.setAlignment(Pos.CENTER);
        saveScore.setOnAction(this::processSaveScore);

        quit = new Button("Exit");
        quit.setPrefSize(200,150);
        quit.setFont(new Font(30));
        quit.setAlignment(Pos.CENTER);
        quit.setOnAction(this::processQuit);

        endOptions = new HBox(tryAgain, saveScore, missedWords, quit);
        endOptions.setSpacing(30);
        endOptions.setAlignment(Pos.CENTER);

        endBox = new VBox(gameOver, lostWord, endOptions);
        endBox.setSpacing(5);
        endBox.setPrefSize(getWidth(), getHeight());
        endBox.setAlignment(Pos.CENTER);
        endBox.setBackground(menuBackgrounds[1]);

        root.getChildren().add(endBox);
    }

    private void processSaveScore(ActionEvent event) {
        TextInputDialog saveDialog = new TextInputDialog();
        saveDialog.setTitle("Save User Score");
        saveDialog.setContentText("Your Name: ");
        Optional<String> userName = saveDialog.showAndWait();
        if (userName.isPresent()) {
            saveData(userName.get());
        }
    }

    private void processLoadScores(ActionEvent event) {
        TableView<ScoreObj> table = new TableView<>();
        TableColumn<ScoreObj, String> nameCol = new TableColumn<>("Name (Difficulty)");
        TableColumn<ScoreObj, Integer> scoreCol = new TableColumn<>("Words Unscrambed");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefSize(300, 800);
        nameCol.getStyleClass().add("colored-col");
        scoreCol.getStyleClass().add("colored-col");
        VBox options;
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("score"));

        table.getColumns().add(nameCol);
        table.getColumns().add(scoreCol);

        Button back = new Button("Back");
        back.setId("back");
        back.setFont(new Font(30));
        back.setAlignment(Pos.CENTER);
        back.setOnAction(this::processAgain);

        for(String[] s : sr.getList()) {
            ScoreObj scObj = new ScoreObj(s[0], Integer.parseInt(s[1]));
            table.getItems().add(scObj);
        }

        options = new VBox(table, back);
        options.setPrefSize(getWidth(), getHeight());
        options.setAlignment(Pos.CENTER);
        options.setSpacing(20);
        this.setFill(ch.getSpecificColor(2));
        root.getChildren().clear();
        root.getChildren().add(options);
    }

    /**
     * This method takes in the player's name and saves their score to a file named Scores.txt.
     * @param str - A string of the player's name
     */
    private void saveData(String str) {
        File saveData = new File("txt_files/Scores.txt");
        Label lbl = new Label();
        sr.addToScores(new ScoreObj(str + " (" + rules.getMode() + ")", wordsUnscrambledCount));
        try {
            FileWriter writer = new FileWriter(saveData);
            sr.clearFile(writer);
            for (String[] score : sr.getList()) {
                writer.write(score[0] + ":" + score[1] + "\n");
            }
            writer.close();
            lbl = new Label("Score Successfully Recorded");
            lbl.setTextFill(ch.getSpecificColor(10));
            endBox.getChildren().add(lbl);
        } catch (IOException e) {
            lbl = new Label("Error: Score Could Not Be Saved");
            lbl.setTextFill(ch.getSpecificColor(2));
        }
    }

    private void processAgain(ActionEvent event) {
        this.setFill(ch.getSpecificColor(0));
        root.getChildren().clear();
        missedWordHolder.clearAllMissedWords();
        initStartMenu();
    }

    private void processMissedWords(ActionEvent event) {
        this.setFill(ch.getSpecificColor(2));
        missedWordHolder.transferToRetrievables();

        String[] missedJumbled = missedWordHolder.getMissedJumbled();
        String[] missedNormal = missedWordHolder.getMissedNormal();

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setPrefSize(getWidth(), getHeight());
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox missedBox = new VBox();
        missedBox.setAlignment(Pos.CENTER);
        missedBox.setPrefSize(getWidth(), getHeight());
        missedBox.setId("missedBox");

        Label missedTitleLabel = new Label("Scrambled --> Word");
        missedTitleLabel.setPrefSize(getWidth(), 200);
        missedTitleLabel.setId("missedTitle");
        missedTitleLabel.setAlignment(Pos.CENTER);
        missedBox.getChildren().add(missedTitleLabel);

        for (int i = 0; i < missedJumbled.length; i++) {
            Label missedLabel = new Label(missedJumbled[i] + " --> " + missedNormal[i]);
            missedLabel.setPrefSize(getWidth(), 200);
            missedLabel.setId("missedLabel");
            missedLabel.setAlignment(Pos.CENTER);
            missedBox.getChildren().add(missedLabel);
        }

        Button back = new Button("Back");
        back.setFont(new Font(30));
        back.setAlignment(Pos.CENTER);
        back.setOnAction(this::processBackToGameOver);
        back.setId("back");

        missedBox.getChildren().add(back);
        scrollPane.setContent(missedBox);
        root.getChildren().clear();
        root.getChildren().add(scrollPane);
    }

    private void processBackToGameOver(ActionEvent event) {
        resetAll("You lost on the word: " + randomWord);
    }

    private void processGiveUp(ActionEvent event) {
        future.cancel(true);
        missedWordHolder.insertPair(jumbled, randomWord);
        attemptCount = 0;
        resetAll("You have forfeited...\nYou lost on the word: " + randomWord);
    }

    /**
     * This method describes the game's rules when on easy mode.
     * @return A string description
     */
    private String getEasyInfo() {
        String str = "You have 5 initial attempts.\n";
        str += "You have a 30 second timer.\n";
        str += "You need to unscramble 10 words to earn attempts.\n";
        str += "Once you unscramble 10 words, you get 5 more attempts.\n";
        str += "Good luck!";
        return str;
    }

    /**
     * This method describes the game's rules when on normal mode.
     * @return A string description
     */
    private String getNormInfo() {
        String str = "You have 3 initial attempts.\n";
        str += "You have a 20 second timer.\n";
        str += "You need to unscramble 5 words to earn attempts.\n";
        str += "Once you unscramble 5 words, you get 1 more attempt.\n";
        str += "Good luck!";
        return str;
    }

    /**
     * This method describes the game's rules when on hard mode.
     * @return A string description
     */
    private String getHardInfo() {
        String str = "You have 3 initial attempts.\n";
        str += "You have a 20 second timer.\n";
        str += "You need to unscramble 10 words to earn attempts.\n";
        str += "Once you unscramble 10 words, you get 1 more attempt.\n";
        str += "The words you get will not have less than 4 letters.\n";
        str += "Good luck!";
        return str;
    }

    /**
     * This method describes the game's rules when on nightmare mode.
     * @return A string description
     */
    private String getExpertInfo() {
        String str = "You have 3 initial attempts.\n";
        str += "You have a 15 second timer.\n";
        str += "You need to unscramble 5 words to earn attempts.\n";
        str += "Once you unscramble 5 words, you get 1 more attempt.\n";
        str += "The words you get will not have less than 8 letters.\n";
        str += "Good luck :)";
        return str;
    }

    private void processQuit(ActionEvent event) {
        System.exit(0);
    }
}