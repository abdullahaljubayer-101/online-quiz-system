package quiz;

import java.io.IOException;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import quiz.ui.Screen;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        stage.setTitle("Online Quiz System");
        stage.setScene(new Scene(Screen.HOME.load(), 900, 700));
        stage.setMinWidth(700);
        stage.setMinHeight(560);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
