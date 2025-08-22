package com.example.logoutpractice;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.*;

public class applicationController {

    // FXML fields are automatically injected by the FXML loader.
    @FXML
    private HBox alphabetBox;
    TextField showField = new TextField();
    private String selectedWord;
    @FXML
    private Label gameOverText;
    @FXML
    private Label winText;
    @FXML
    private Label goodGuessText;
    @FXML
    private Label wrongGuessText;
    @FXML
    private TextField userAlphabet;
    @FXML
    private Button submitButton;
    @FXML
    private Circle head;
    @FXML
    private Line hand1;
    @FXML
    private Line hand2;
    @FXML
    private Line body;
    @FXML
    private Line leg1;
    @FXML
    private Line leg2;


    private Set<Character> allUserInput;
    private int wrongGuessCount = 0;
    private int rightGuessCount = 0;

    public void fadeAnimation(Label targetLabel) {
        // 1. Make the label visible and set opacity to 0 to prepare for fade-in
        targetLabel.setOpacity(0.0);
        targetLabel.setVisible(true);

        // 2. Create the fade-in transition
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.0), targetLabel);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        // 3. Create a pause transition to hold the label on screen
        PauseTransition pause = new PauseTransition(Duration.seconds(2.0));

        // 4. Create the fade-out transition
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1.0), targetLabel);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        // 5. Chain the animations together
        SequentialTransition sequentialTransition = new SequentialTransition(fadeIn, pause, fadeOut);

        // 6. Set the onFinished handler to hide the label after all transitions are complete
        sequentialTransition.setOnFinished(event -> {
            targetLabel.setVisible(false);
        });

        // 7. Play the sequence
        sequentialTransition.play();
    }

    /**
     * This method is automatically called by the FXML loader after all @FXML fields
     * have been injected. This is the ideal place for initialization logic.
     */
    @FXML
    public void initialize() {
        // Select a random word when the controller is initialized.
        this.allUserInput = new HashSet<>();
        gameOverText.setVisible(false);
        winText.setVisible(false);
        wrongGuessText.setVisible(false);
        goodGuessText.setVisible(false);
        head.setVisible(false);
        hand1.setVisible(false);
        hand2.setVisible(false);
        body.setVisible(false);
        leg1.setVisible(false);
        leg2.setVisible(false);
        selectedWord = selectRandomWord().toUpperCase();
        System.out.println(selectedWord);
        gameOverText.setText("Game over -__- Correct Word was : " + selectedWord);
        if (selectedWord != null) {
            // Populate the HBox with a TextField for each letter of the word.
            // Initially, each TextField will display an underscore.
            String temp = "";
            for (int i = 0; i < selectedWord.length(); i++) {
                temp += (char) '-';
            }
            showField.setText(temp);
            showField.setStyle("-fx-alignment: center;-fx-font-size: 24px;");
            showField.setEditable(false);
            alphabetBox.getChildren().add((Node) showField);
            showField.setVisible(true);
        } else {
            System.err.println("Could not initialize game: no word was selected.");
        }
    }

    public void handleWrongGuess(int count) {
        if (count == 1) {
            head.setVisible(true);
        } else if (count == 2) {
            hand1.setVisible(true);
        } else if (count == 3) {
            hand2.setVisible(true);
        } else if (count == 4) {
            body.setVisible(true);
        } else if (count == 5) {
            leg1.setVisible(true);
        } else if (count >= 6) {
            leg2.setVisible(true);
            gameOverText.setVisible(true);
            submitButton.setDisable(true);
        }
    }

    public void handleSubmit() {
        String temp = userAlphabet.getText().trim();
        char input = temp.toUpperCase().charAt(0);
        userAlphabet.clear();
        boolean select_has_it = false;
        boolean repeat_input = false;

        for (int i = 0; i < selectedWord.length(); i++) {
            if (selectedWord.charAt(i) == input) {
                select_has_it = true;
            }
            if (allUserInput.contains(input)) {
                repeat_input = true;
                break;
            }
        }

        if (select_has_it && !repeat_input) {
            char text[] = showField.getText().toCharArray();
            fadeAnimation(goodGuessText);
            for (int i = 0; i < selectedWord.length(); i++) {
                if (selectedWord.charAt(i) == input) {
                    text[i] = input;
                    showField.setText(new String(text));
                }
            }
            if (showField.getText().equals(selectedWord)) {
                winText.setVisible(true);
                submitButton.setDisable(true);
            }
        } else {
            wrongGuessCount++;
            fadeAnimation(wrongGuessText);
            handleWrongGuess(wrongGuessCount);
        }
        allUserInput.add(input);
    }


    public static String selectRandomWord() {
        List<String> words = new ArrayList<>();
        // Use the ClassLoader to get an InputStream for the resource.
        // The path should not have a leading slash when you get it from the class loader.
        try (InputStream inputStream = applicationController.class.getResourceAsStream("/words.txt"); Scanner scanner = new Scanner(inputStream)) {
            while (scanner.hasNextLine()) {
                String word = scanner.nextLine().trim();
                if (!word.isEmpty()) {
                    words.add(word);
                }
            }
        } catch (Exception e) {
            // Using a generic Exception catch is fine here since the getResourceAsStream
            // method doesn't throw a specific FileNotFoundException.
            System.err.println("Error: 'words.txt' file not found or could not be read.");
            e.printStackTrace();
            return null;
        }

        if (words.isEmpty()) {
            System.err.println("Error: The 'words.txt' file is empty or contains no valid words.");
            return null;
        }

        Random random = new Random();
        int randomIndex = random.nextInt(words.size());
        return words.get(randomIndex);
    }
}
