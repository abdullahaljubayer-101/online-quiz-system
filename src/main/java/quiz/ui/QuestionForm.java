package quiz.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import quiz.model.Question;

// The card where a teacher writes one question.
class QuestionForm extends VBox {

    private final int number;
    private final TextField questionField = new TextField();
    private final List<TextField> optionFields = new ArrayList<>();
    private final ToggleGroup answerGroup = new ToggleGroup();

    QuestionForm(int number) {
        this.number = number;

        Label title = new Label("Question " + number);
        title.getStyleClass().add("card-title");
        questionField.setPromptText("Write the question");

        getStyleClass().add("card");
        getChildren().addAll(title, questionField, new Label("Options (select the right one)"));

        for (int i = 0; i < Question.OPTION_COUNT; i++)
            getChildren().add(optionRow(Question.letter(i)));
    }

    private HBox optionRow(String letter) {
        RadioButton answerButton = new RadioButton(letter);
        answerButton.setToggleGroup(answerGroup);

        TextField field = new TextField();
        field.setPromptText("Option " + letter);
        optionFields.add(field);
        HBox.setHgrow(field, Priority.ALWAYS);

        HBox row = new HBox(answerButton, field);
        row.getStyleClass().add("option-row");

        return row;
    }

    void show(Question question) {
        questionField.setText(question.text());

        for (int i = 0; i < optionFields.size(); i++)
            optionFields.get(i).setText(question.options().get(i));

        answerGroup.selectToggle(answerGroup.getToggles().get(question.answer()));
    }

    // Reads the card. Something missing throws an error with a message to show.
    Question read() {
        String text = readText(questionField, "the question");
        List<String> options = new ArrayList<>();

        for (int i = 0; i < optionFields.size(); i++)
            options.add(readText(optionFields.get(i), "option " + Question.letter(i)));

        int answer = answerGroup.getToggles().indexOf(answerGroup.getSelectedToggle());

        if (answer == -1)
            throw new IllegalArgumentException("Question " + number + ": select the right option.");

        return new Question(text, options, answer);
    }

    private String readText(TextField field, String name) {
        String text = field.getText().strip();

        if (text.isEmpty()) {
            field.requestFocus();
            throw new IllegalArgumentException("Question " + number + ": write " + name + ".");
        }

        return text;
    }
}
