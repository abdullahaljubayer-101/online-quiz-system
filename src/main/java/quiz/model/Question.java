package quiz.model;

import java.util.List;

// One question with four options. The answer is the position of the right option, from 0 to 3.
public record Question(String text, List<String> options, int answer) {

    public static final int OPTION_COUNT = 4;

    // Shows an option's position as a letter: 0 is A, 1 is B.
    public static String letter(int option) {
        return String.valueOf((char) ('A' + option));
    }
}
