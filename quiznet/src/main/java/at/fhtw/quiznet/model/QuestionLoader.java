package at.fhtw.quiznet.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads a question catalog from a CSV file.
 * Format per line: type;question;answers;correct  (answers separated by '|').
 * Types: MC (correct = option index), TF (0 = Wahr, 1 = Falsch), EST (answers empty, correct = number).
 * The header line "type;..." and empty lines are skipped.
 */
public class QuestionLoader {

    public List<Question> load(Path file) throws IOException, QuestionFormatException {
        List<Question> questions = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("type;")) {
                    continue;
                }
                questions.add(parseLine(line, lineNumber));
            }
        }
        return questions;
    }

    private Question parseLine(String line, int lineNumber) throws QuestionFormatException {
        String[] cols = line.split(";", -1);
        if (cols.length != 4) {
            throw new QuestionFormatException("Erwartet 4 Spalten, gefunden " + cols.length, lineNumber);
        }
        String type = cols[0].trim();
        String text = cols[1].trim();
        List<String> options = Arrays.asList(cols[2].split("\\|"));

        int correct;
        try {
            correct = Integer.parseInt(cols[3].trim());
        } catch (NumberFormatException e) {
            throw new QuestionFormatException("Richtige Antwort ist keine Zahl: " + cols[3], lineNumber, e);
        }

        try {
            if (type.equals("MC")) {
                return new MultipleChoiceQuestion(text, options, correct);
            } else if (type.equals("TF")) {
                if (correct != 0 && correct != 1) {
                    throw new QuestionFormatException("Bei TF muss die richtige Antwort 0 oder 1 sein", lineNumber);
                }
                return new TrueFalseQuestion(text, correct == 0);
            } else if (type.equals("EST")) {
                return new EstimateQuestion(text, correct);
            } else {
                throw new QuestionFormatException("Unbekannter Fragetyp: " + type, lineNumber);
            }
        } catch (IllegalArgumentException e) {
            // thrown by the Question constructors (empty text, too few options, ...)
            throw new QuestionFormatException(e.getMessage(), lineNumber, e);
        }
    }
}
