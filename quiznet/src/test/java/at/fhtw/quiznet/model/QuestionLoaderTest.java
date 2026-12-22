package at.fhtw.quiznet.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for QuestionLoader. */
class QuestionLoaderTest {

    @TempDir
    Path tempDir;

    private Path writeCsv(String content) throws Exception {
        Path file = tempDir.resolve("test.csv");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void validFileLoadsAllQuestions() throws Exception {
        Path file = writeCsv("type;question;answers;correct\n"
                + "MC;Hauptstadt von Österreich?;Wien|Graz|Linz;0\n"
                + "\n"
                + "TF;Die Erde ist flach.;Wahr|Falsch;1\n");

        List<Question> questions = new QuestionLoader().load(file);

        assertEquals(2, questions.size());
        assertInstanceOf(MultipleChoiceQuestion.class, questions.get(0));
        assertEquals("Hauptstadt von Österreich?", questions.get(0).getText());
        assertInstanceOf(TrueFalseQuestion.class, questions.get(1));
        assertTrue(questions.get(1).checkAnswer("1"));
    }

    @Test
    void sampleFileLoads() throws Exception {
        List<Question> questions = new QuestionLoader().load(Path.of("questions", "sample.csv"));
        assertFalse(questions.isEmpty());
    }

    @Test
    void wrongColumnCountReportsLineNumber() throws Exception {
        Path file = writeCsv("type;question;answers;correct\n"
                + "MC;Frage 1;A|B;0\n"
                + "MC;Frage 2;A|B\n");

        QuestionFormatException e = assertThrows(QuestionFormatException.class,
                () -> new QuestionLoader().load(file));
        assertEquals(3, e.getLineNumber());
    }

    @Test
    void unknownTypeThrows() throws Exception {
        Path file = writeCsv("XX;Frage;A|B;0\n");
        QuestionFormatException e = assertThrows(QuestionFormatException.class,
                () -> new QuestionLoader().load(file));
        assertEquals(1, e.getLineNumber());
    }

    @Test
    void correctAnswerNotANumberThrows() throws Exception {
        Path file = writeCsv("MC;Frage;A|B;abc\n");
        assertThrows(QuestionFormatException.class, () -> new QuestionLoader().load(file));
    }

    @Test
    void correctIndexOutOfRangeThrows() throws Exception {
        Path file = writeCsv("MC;Frage;A|B;5\n");
        assertThrows(QuestionFormatException.class, () -> new QuestionLoader().load(file));
    }

    @Test
    void tooFewOptionsThrows() throws Exception {
        Path file = writeCsv("MC;Frage;Nur eine;0\n");
        assertThrows(QuestionFormatException.class, () -> new QuestionLoader().load(file));
    }

    @Test
    void emptyQuestionTextThrows() throws Exception {
        Path file = writeCsv("MC; ;A|B;0\n");
        assertThrows(QuestionFormatException.class, () -> new QuestionLoader().load(file));
    }

    @Test
    void estimateQuestionLoads() throws Exception {
        Path file = writeCsv("EST;Jahr?;;1995\n");
        List<Question> questions = new QuestionLoader().load(file);
        assertInstanceOf(EstimateQuestion.class, questions.get(0));
        assertEquals("1995", questions.get(0).getCorrectAnswer());
    }

    @Test
    void tooManyOptionsThrows() throws Exception {
        Path file = writeCsv("MC;Frage;A|B|C|D|E;0\n");
        assertThrows(QuestionFormatException.class, () -> new QuestionLoader().load(file));
    }
}
