package at.fhtw.quiznet.ui;

import at.fhtw.quiznet.client.QuizClient;
import at.fhtw.quiznet.net.AnswerMessage;
import java.io.IOException;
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

    public void setClient(QuizClient client) {
        this.client = client;
    }

    public void displayQuestion(String questionText, String a, String b, String c, String d) {
        questionLabel.setText(questionText);
        optionAButton.setText(a);
        optionBButton.setText(b);
        optionCButton.setText(c);
        optionDButton.setText(d);
        feedbackLabel.setText("");
        setOptionsDisabled(false);
    }

    @FXML
    private void onSelectA() {
        submitAnswer(optionAButton.getText());
    }

    @FXML
    private void onSelectB() {
        submitAnswer(optionBButton.getText());
    }

    @FXML
    private void onSelectC() {
        submitAnswer(optionCButton.getText());
    }

    @FXML
    private void onSelectD() {
        submitAnswer(optionDButton.getText());
    }

    private void submitAnswer(String answer) {
        setOptionsDisabled(true);
        if (client == null) {
            feedbackLabel.setText("Няма активен клиент.");
            return;
        }
        try {
            client.send(new AnswerMessage(answer));
            feedbackLabel.setText("Отговорът е изпратен.");
        } catch (IOException e) {
            feedbackLabel.setText("Грешка при изпращане: " + e.getMessage());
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
