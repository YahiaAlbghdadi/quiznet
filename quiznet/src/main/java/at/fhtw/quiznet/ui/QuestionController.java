package at.fhtw.quiznet.ui;

import at.fhtw.quiznet.client.QuizClient;
import at.fhtw.quiznet.net.AnswerMessage;
import at.fhtw.quiznet.net.QuestionMessage;
import at.fhtw.quiznet.net.RoundMessage;
import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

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
    private HBox estimateBox;

    @FXML
    private TextField estimateField;

    @FXML
    private Label feedbackLabel;

    private QuizClient client;
    private int questionNr;

    public void setClient(QuizClient client) {
        this.client = client;
    }

    /** Shows the question; buttons without an option are hidden, estimate questions get a text field. */
    public void displayQuestion(QuestionMessage question) {
        questionNr = question.getQuestionNr();
        questionLabel.setText(questionNr + ". " + question.getText());
        List<String> options = question.getOptions();
        Button[] buttons = {optionAButton, optionBButton, optionCButton, optionDButton};
        for (int i = 0; i < buttons.length; i++) {
            boolean hasOption = i < options.size();
            buttons[i].setText(hasOption ? options.get(i) : "");
            buttons[i].setVisible(hasOption);
            buttons[i].setManaged(hasOption);
            buttons[i].setDisable(false);
        }
        boolean isEstimate = options.isEmpty();
        estimateBox.setVisible(isEstimate);
        estimateBox.setManaged(isEstimate);
        estimateBox.setDisable(false);
        estimateField.clear();
        feedbackLabel.setText("");
    }

    /** Shows the correct answer and the points of this player. */
    public void showRoundResult(RoundMessage round) {
        setInputDisabled(true);
        feedbackLabel.setText("Correct answer: " + round.getCorrectAnswer()
                + " (+" + round.getPoints() + " points)");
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

    @FXML
    private void onSubmitEstimate() {
        try {
            submitAnswer(Integer.parseInt(estimateField.getText().trim()));
        } catch (NumberFormatException e) {
            feedbackLabel.setText("Please enter a whole number.");
        }
    }

    private void submitAnswer(int answer) {
        setInputDisabled(true);
        if (client == null) {
            feedbackLabel.setText("No active client.");
            return;
        }
        try {
            client.send(new AnswerMessage(questionNr, answer));
            feedbackLabel.setText("Answer submitted.");
        } catch (IOException e) {
            feedbackLabel.setText("Failed to send answer: " + e.getMessage());
            setInputDisabled(false);
        }
    }

    private void setInputDisabled(boolean disabled) {
        optionAButton.setDisable(disabled);
        optionBButton.setDisable(disabled);
        optionCButton.setDisable(disabled);
        optionDButton.setDisable(disabled);
        estimateBox.setDisable(disabled);
    }
}
