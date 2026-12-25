package quiz.ui;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

// The three screens of the app and how to move between them.
public enum Screen {
    HOME("home.fxml"),
    TEACHER("teacher.fxml"),
    STUDENT("student.fxml");

    private final String file;

    Screen(String file) {
        this.file = file;
    }

    public Parent load() throws IOException {
        return FXMLLoader.load(Screen.class.getResource("/quiz/" + file));
    }

    // Replaces the screen that the given button or label is on.
    void openFrom(Node node) throws IOException {
        node.getScene().setRoot(load());
    }
}
