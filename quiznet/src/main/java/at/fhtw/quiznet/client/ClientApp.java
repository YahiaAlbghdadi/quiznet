package at.fhtw.quiznet.client;

import at.fhtw.quiznet.net.JoinMessage;
import at.fhtw.quiznet.net.Message;
import at.fhtw.quiznet.net.MessageParser;
import at.fhtw.quiznet.net.QuestionMessage;
import at.fhtw.quiznet.net.ResultMessage;
import at.fhtw.quiznet.ui.ConnectController;
import at.fhtw.quiznet.ui.LobbyController;
import at.fhtw.quiznet.ui.QuestionController;
import at.fhtw.quiznet.ui.ResultController;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientApp extends Application {
    private Stage primaryStage;
    private final QuizClient client = new QuizClient();
    private final MessageParser parser = new MessageParser();

    private LobbyController lobbyController;
    private QuestionController questionController;
    private ResultController resultController;

    @Override
    public void start(Stage stage) throws IOException {
        this.primaryStage = stage;
        this.primaryStage.setTitle("QuizNet - Client");
        this.primaryStage.setOnCloseRequest(event -> client.disconnect());
        showConnectView();
        this.primaryStage.show();
    }

    public void showConnectView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ClientApp.class.getResource("/at/fhtw/quiznet/ui/connect-view.fxml"));
        Scene scene = new Scene(loader.load(), 460, 340);
        ConnectController controller = loader.getController();
        controller.init(this, client);
        primaryStage.setScene(scene);
    }

    public void showLobbyView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ClientApp.class.getResource("/at/fhtw/quiznet/ui/lobby-view.fxml"));
        Scene scene = new Scene(loader.load(), 460, 380);
        lobbyController = loader.getController();
        questionController = null;
        resultController = null;
        primaryStage.setScene(scene);
    }

    public void showQuestionView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ClientApp.class.getResource("/at/fhtw/quiznet/ui/question-view.fxml"));
        Scene scene = new Scene(loader.load(), 540, 420);
        questionController = loader.getController();
        questionController.setClient(client);
        lobbyController = null;
        resultController = null;
        primaryStage.setScene(scene);
    }

    public void showResultView() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ClientApp.class.getResource("/at/fhtw/quiznet/ui/result-view.fxml"));
        Scene scene = new Scene(loader.load(), 460, 380);
        resultController = loader.getController();
        resultController.setOnBackToConnect(() -> {
            client.disconnect();
            try {
                showConnectView();
            } catch (IOException ignored) {
            }
        });
        lobbyController = null;
        questionController = null;
        primaryStage.setScene(scene);
    }

    public void handleServerLine(String rawLine) {
        try {
            Message message = parser.parse(rawLine);
            if (message instanceof JoinMessage joinMessage) {
                if (lobbyController == null) {
                    showLobbyView();
                }
                List<String> players = Arrays.stream(joinMessage.getPlayerName().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();
                if (players.size() > 1) {
                    lobbyController.setPlayers(players);
                } else if (players.size() == 1) {
                    lobbyController.addPlayer(players.get(0));
                }
            } else if (message instanceof QuestionMessage questionMessage) {
                if (questionController == null) {
                    showQuestionView();
                }
                String[] parts = questionMessage.getPayload().split("\\|");
                String prompt = parts.length > 0 ? parts[0] : "";
                String a = parts.length > 1 ? parts[1] : "";
                String b = parts.length > 2 ? parts[2] : "";
                String c = parts.length > 3 ? parts[3] : "";
                String d = parts.length > 4 ? parts[4] : "";
                questionController.displayQuestion(prompt, a, b, c, d);
            } else if (message instanceof ResultMessage resultMessage) {
                if (resultController == null) {
                    showResultView();
                }
                List<String> rankings = Arrays.stream(resultMessage.getSummary().split(";"))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();
                resultController.setResults("Final Scoreboard", rankings);
            }
        } catch (Exception e) {
            if (lobbyController != null) {
                lobbyController.setStatus("Protocol error: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
