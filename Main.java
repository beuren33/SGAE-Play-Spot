import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/view/LoginView.fxml"));
        primaryStage.setScene(new Scene(root));
        primaryStage.setTitle("Play Spot - Login");
        primaryStage.setMaximized(true);
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("Pressione ESC para sair do modo tela cheia");
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.keyCombination("ESC"));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}