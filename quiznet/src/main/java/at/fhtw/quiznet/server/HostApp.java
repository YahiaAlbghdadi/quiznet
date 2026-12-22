package at.fhtw.quiznet.server;

import at.fhtw.quiznet.ui.HostController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Entry point for the host (server) GUI. */
public class HostApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(HostApp.class.getResource("/at/fhtw/quiznet/ui/host-view.fxml"));
        stage.setTitle("QuizNet – Host");
        stage.setScene(new Scene(loader.load(), 720, 480));

        HostController controller = loader.getController();
        stage.setOnCloseRequest(event -> controller.shutdown());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
