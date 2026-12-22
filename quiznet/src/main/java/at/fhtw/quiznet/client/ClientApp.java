package at.fhtw.quiznet.client;

import at.fhtw.quiznet.net.ErrorMessage;
import at.fhtw.quiznet.net.Message;
import at.fhtw.quiznet.net.MessageParser;
import at.fhtw.quiznet.net.PlayersMessage;
import at.fhtw.quiznet.net.QuestionMessage;
import at.fhtw.quiznet.net.ResultMessage;
import at.fhtw.quiznet.net.RoundMessage;
import at.fhtw.quiznet.net.WelcomeMessage;
import at.fhtw.quiznet.ui.ConnectController;
import at.fhtw.quiznet.ui.LobbyController;
import at.fhtw.quiznet.ui.QuestionController;
import at.fhtw.quiznet.ui.ResultController;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientApp extends Application {
    private Stage primaryStage;
    private final QuizClient client = new QuizClient();
    private final MessageParser parser = new MessageParser();

    // only the controller of the screen that is currently shown is not null
    private ConnectController connectController;
    private LobbyController lobbyController;
    private QuestionController questionController;
    private ResultController resultController;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("QuizNet - Client");
        this.primaryStage.setOnCloseRequest(event -> client.disconnect());
        showConnectView(null);
        this.primaryStage.show();
    }

    /** Loads an FXML view and puts it on the stage. Returns the loader to get the controller. */
    private FXMLLoader showView(String fxml, double width, double height) {
        FXMLLoader loader = new FXMLLoader(ClientApp.class.getResource("/at/fhtw/quiznet/ui/" + fxml));
        try {
            primaryStage.setScene(new Scene(loader.load(), width, height));
        } catch (IOException e) {
            throw new RuntimeException("Could not load " + fxml, e);
        }
        connectController = null;
        lobbyController = null;
        questionController = null;
        resultController = null;
        return loader;
    }

    /** Shows the connect screen, optionally with an error / status text. */
    public void showConnectView(String status) {
        connectController = showView("connect-view.fxml", 460, 340).getController();
        connectController.init(this, client);
        if (status != null) {
            connectController.showStatus(status);
        }
    }

    private void showLobbyView() {
        lobbyController = showView("lobby-view.fxml", 460, 380).getController();
    }

    private void showQuestionView() {
        questionController = showView("question-view.fxml", 540, 420).getController();
        questionController.setClient(client);
    }

    private void showResultView() {
        resultController = showView("result-view.fxml", 460, 380).getController();
        resultController.setOnBackToConnect(() -> {
            client.disconnect();
            showConnectView(null);
        });
    }

    /** Called on the JavaFX thread for every line the server sends. */
    public void handleServerLine(String rawLine) {
        Message message;
        try {
            message = parser.parse(rawLine);
        } catch (IllegalArgumentException e) {
            showError("Invalid message from server: " + e.getMessage());
            return;
        }

        if (message instanceof WelcomeMessage) {
            showLobbyView();
        } else if (message instanceof ErrorMessage) {
            String text = ((ErrorMessage) message).getText();
            if (connectController != null) {
                // join was rejected (e.g. name taken) -> close the connection, user can try again
                client.disconnect();
                connectController.showStatus(text);
            } else {
                showError(text);
            }
        } else if (message instanceof PlayersMessage) {
            if (lobbyController != null) {
                lobbyController.setPlayers(((PlayersMessage) message).getPlayerNames());
            }
        } else if (message instanceof QuestionMessage) {
            QuestionMessage question = (QuestionMessage) message;
            if (questionController == null) {
                showQuestionView();
            }
            questionController.displayQuestion(question);
        } else if (message instanceof RoundMessage) {
            if (questionController != null) {
                questionController.showRoundResult((RoundMessage) message);
            }
        } else if (message instanceof ResultMessage) {
            showResultView();
            resultController.setResults("Final Scoreboard", ((ResultMessage) message).getRankings());
        } else {
            showError("Unexpected message from server: " + rawLine);
        }
    }

    /** Called on the JavaFX thread when connecting fails or the connection is lost. */
    public void handleConnectionError(String text) {
        if (resultController != null) {
            return; // game is over, the server closing the connection is expected
        }
        client.disconnect();
        showConnectView(text);
    }

    /** Shows an error on the screen that is currently visible. */
    private void showError(String text) {
        if (connectController != null) {
            connectController.showStatus(text);
        } else if (lobbyController != null) {
            lobbyController.setStatus(text);
        } else if (questionController != null) {
            questionController.showFeedback(text);
        } else {
            System.err.println(text);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
