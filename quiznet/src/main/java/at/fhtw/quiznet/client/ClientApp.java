package at.fhtw.quiznet.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Entry point for the player client GUI. */
public class ClientApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(ClientApp.class.getResource("/at/fhtw/quiznet/ui/connect-view.fxml"));
        stage.setTitle("QuizNet");
        stage.setScene(new Scene(loader.load(), 640, 480));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
