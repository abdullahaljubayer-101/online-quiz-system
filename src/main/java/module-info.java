module quiz {
    requires javafx.controls;
    requires javafx.fxml;

    exports quiz;
    opens quiz.ui to javafx.fxml;
}
