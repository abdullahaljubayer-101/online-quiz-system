package quiz.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import quiz.model.Question;
import quiz.store.QuizStore;

public class StudentController {

    private static final int QUIZ_SECONDS = 10 * 60;

    private final List<QuestionCard> cards = new ArrayList<>();
    private final Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> countDown()));
    private int secondsLeft = QUIZ_SECONDS;
    private boolean askedAboutBlanks;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private VBox questionList;

    @FXML
    private Label time;

    @FXML
    private Label message;

    @FXML
    private Button startButton;

    @FXML
    private Button submitButton;

    @FXML
    void initialize() {
        showTime();

        try {
            for (Question question : new QuizStore().load())
                cards.add(new QuestionCard(cards.size() + 1, question));

            if (cards.isEmpty())
                Message.error(message, "There is no quiz yet. A teacher has to write one first.");
        } catch (IOException e) {
            Message.error(message, "Could not read the quiz. Please ask the teacher to save it again.");
        }

        startButton.setDisable(cards.isEmpty());
    }

    @FXML
    void start() {
        questionList.getChildren().setAll(cards);
        submitButton.setDisable(false);

        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
    }

    private void countDown() {
        secondsLeft--;
        showTime();

        if (secondsLeft == 0)
            finish("Time is up.");
    }

    private void showTime() {
        time.setText(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60));
    }

    @FXML
    void submit() {
        long blanks = cards.stream().filter(card -> !card.isAnswered()).count();

        // Warn once, then let the student submit anyway.
        if (blanks > 0 && !askedAboutBlanks) {
            askedAboutBlanks = true;
            Message.error(message, blanks + " not answered yet. Press Submit again to finish anyway.");
            return;
        }

        finish("Quiz submitted.");
    }

    private void finish(String reason) {
        timer.stop();
        submitButton.setDisable(true);
        cards.forEach(QuestionCard::showResult);

        long mark = cards.stream().filter(QuestionCard::isRight).count();
        Message.success(message, reason + " Mark: " + mark + "/" + cards.size());
        scrollPane.setVvalue(0);
    }

    @FXML
    void goHome(ActionEvent event) throws IOException {
        timer.stop();
        Screen.HOME.openFrom((Node) event.getSource());
    }
}
