package quiz.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import quiz.model.Question;
import quiz.store.QuizStore;

public class TeacherController {

    private final QuizStore store = new QuizStore();
    private final List<QuestionForm> forms = new ArrayList<>();

    @FXML
    private VBox questionList;

    @FXML
    private Label message;

    // Runs when the screen opens. The saved quiz is shown, so it can be changed.
    @FXML
    void initialize() {
        for (int number = 1; number <= QuizStore.QUESTION_COUNT; number++)
            forms.add(new QuestionForm(number));

        questionList.getChildren().addAll(forms);

        try {
            List<Question> questions = store.load();

            for (int i = 0; i < questions.size(); i++)
                forms.get(i).show(questions.get(i));
        } catch (IOException e) {
            Message.error(message, "Could not read the saved quiz. Saving a new one will replace it.");
        }
    }

    @FXML
    void save() {
        try {
            store.save(forms.stream().map(QuestionForm::read).toList());
            Message.success(message, "Quiz saved. Students can take it now.");
        } catch (IllegalArgumentException e) {
            Message.error(message, e.getMessage());
        } catch (IOException e) {
            Message.error(message, "Could not save the quiz.");
        }
    }

    @FXML
    void goHome(ActionEvent event) throws IOException {
        Screen.HOME.openFrom((Node) event.getSource());
    }
}
