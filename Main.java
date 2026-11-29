
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Scene scene = new Scene(
            Dashboard.createDashboard(stage),
            1000,
            650
        );

        stage.setTitle(
            "Smart Lost and Found Matching System"
        );

        stage.setMinWidth(850);
        stage.setMinHeight(550);

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
