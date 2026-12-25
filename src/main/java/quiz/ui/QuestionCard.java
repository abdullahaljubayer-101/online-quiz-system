package quiz.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

import quiz.model.Question;

// The card where a student answers one question.
class QuestionCard extends VBox {

    private final Question question;
    private final List<RadioButton> optionButtons = new ArrayList<>();
    private final ToggleGroup group = new ToggleGroup();

    QuestionCard(int number, Question question) {
        this.question = question;

        Label title = new Label(number + ". " + question.text());
        title.getStyleClass().add("card-title");
        title.setWrapText(true);

        getStyleClass().add("card");
        getChildren().add(title);

        for (int i = 0; i < question.options().size(); i++) {
            RadioButton button = new RadioButton(Question.letter(i) + ".  " + question.options().get(i));
            button.setToggleGroup(group);
            button.setWrapText(true);
            optionButtons.add(button);
        }

        getChildren().addAll(optionButtons);
    }

    boolean isAnswered() {
        return group.getSelectedToggle() != null;
    }

    boolean isRight() {
        return optionButtons.get(question.answer()).isSelected();
    }

    // Locks the card and shows the right option in green and a wrong choice in red.
    void showResult() {
        for (RadioButton button : optionButtons) {
            button.setMouseTransparent(true);
            button.setFocusTraversable(false);

            if (button.isSelected() && !isRight())
                button.getStyleClass().add("wrong");
        }

        optionButtons.get(question.answer()).getStyleClass().add("right");
    }
}
