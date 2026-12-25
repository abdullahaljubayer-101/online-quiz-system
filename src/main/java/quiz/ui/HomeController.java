package quiz.ui;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;

public class HomeController {

    @FXML
    void openTeacher(ActionEvent event) throws IOException {
        Screen.TEACHER.openFrom((Node) event.getSource());
    }

    @FXML
    void openStudent(ActionEvent event) throws IOException {
        Screen.STUDENT.openFrom((Node) event.getSource());
    }
}
