package at.fhtw.quiznet.ui;

import at.fhtw.quiznet.client.QuizClient;
import at.fhtw.quiznet.net.AnswerMessage;
import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class QuestionController {
    @FXML
    private Label questionLabel;

    @FXML
    private Button optionAButton;

    @FXML
    private Button optionBButton;

    @FXML
    private Button optionCButton;

    @FXML
    private Button optionDButton;

    @FXML
    private Label feedbackLabel;

    private QuizClient client;
    private int questionNr;

    public void setClient(QuizClient client) {
        this.client = client;
    }

    /** Shows the question; buttons without an option (e.g. true/false questions) are hidden. */
    public void displayQuestion(int questionNr, String questionText, List<String> options) {
        this.questionNr = questionNr;
        questionLabel.setText(questionNr + ". " + questionText);
        Button[] buttons = {optionAButton, optionBButton, optionCButton, optionDButton};
        for (int i = 0; i < buttons.length; i++) {
            boolean hasOption = i < options.size();
            buttons[i].setText(hasOption ? options.get(i) : "");
            buttons[i].setVisible(hasOption);
            buttons[i].setManaged(hasOption);
            buttons[i].setDisable(false);
        }
        feedbackLabel.setText("");
    }

    public void showFeedback(String text) {
        feedbackLabel.setText(text);
    }

    @FXML
    private void onSelectA() {
        submitAnswer(0);
    }

    @FXML
    private void onSelectB() {
        submitAnswer(1);
    }

    @FXML
    private void onSelectC() {
        submitAnswer(2);
    }

    @FXML
    private void onSelectD() {
        submitAnswer(3);
    }

    private void submitAnswer(int answerIndex) {
        setOptionsDisabled(true);
        if (client == null) {
            feedbackLabel.setText("No active client.");
            return;
        }
        try {
            client.send(new AnswerMessage(questionNr, answerIndex));
            feedbackLabel.setText("Answer submitted.");
        } catch (IOException e) {
            feedbackLabel.setText("Failed to send answer: " + e.getMessage());
            setOptionsDisabled(false);
        }
    }

    private void setOptionsDisabled(boolean disabled) {
        optionAButton.setDisable(disabled);
        optionBButton.setDisable(disabled);
        optionCButton.setDisable(disabled);
        optionDButton.setDisable(disabled);
    }
}
