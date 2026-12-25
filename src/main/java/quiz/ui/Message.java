package quiz.ui;

import javafx.scene.control.Label;

// Shows the result of the last action in green or red.
class Message {

    static void success(Label label, String text) {
        show(label, text, "success");
    }

    static void error(Label label, String text) {
        show(label, text, "error");
    }

    private static void show(Label label, String text, String style) {
        label.getStyleClass().removeAll("success", "error");
        label.getStyleClass().add(style);
        label.setText(text);
    }
}
