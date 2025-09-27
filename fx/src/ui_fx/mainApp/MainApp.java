package ui_fx.mainApp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui_fx.theme.ThemeManager;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // טוען את ה-FXML הראשי
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/resources/ui_fx/mainSystem/mainSystem.fxml"
        ));
        Scene scene = new Scene(loader.load(), 870, 600);
        stage.setMinWidth(1020);
        stage.setMinHeight(650);
        stage.setTitle("S-Emulator");
        stage.setScene(scene);
        stage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}
