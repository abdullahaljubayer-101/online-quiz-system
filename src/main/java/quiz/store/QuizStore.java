package quiz.store;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import quiz.model.Question;

// Saves the quiz in a text file. Every question takes six lines:
// the question, its four options and the letter of the right option.
public class QuizStore {

    public static final int QUESTION_COUNT = 10;

    private static final Path FILE = Path.of("data", "quiz.txt");
    private static final int LINES_PER_QUESTION = 1 + Question.OPTION_COUNT + 1;

    // Gives an empty list when no quiz has been saved yet.
    public List<Question> load() throws IOException {
        List<Question> questions = new ArrayList<>();

        if (!Files.exists(FILE))
            return questions;

        List<String> lines = Files.readAllLines(FILE).stream().filter(line -> !line.isBlank()).toList();

        if (lines.size() != QUESTION_COUNT * LINES_PER_QUESTION)
            throw new IOException("The quiz file is not complete.");

        for (int i = 0; i < lines.size(); i += LINES_PER_QUESTION) {
            int answer = "ABCD".indexOf(lines.get(i + LINES_PER_QUESTION - 1));

            if (answer == -1)
                throw new IOException("The quiz file has a wrong answer letter.");

            questions.add(new Question(lines.get(i), lines.subList(i + 1, i + 1 + Question.OPTION_COUNT), answer));
        }

        return questions;
    }

    public void save(List<Question> questions) throws IOException {
        List<String> lines = new ArrayList<>();

        for (Question question : questions) {
            lines.add(question.text());
            lines.addAll(question.options());
            lines.add(Question.letter(question.answer()));
            lines.add("");
        }

        Files.createDirectories(FILE.getParent());
        Files.write(FILE, lines);
    }
}
