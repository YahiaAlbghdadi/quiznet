package at.fhtw.quiznet.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for the Question hierarchy. */
class QuestionTest {

    @Test
    void multipleChoiceChecksIndex() {
        Question q = new MultipleChoiceQuestion("Frage?", List.of("A", "B", "C"), 2);
        assertTrue(q.checkAnswer("2"));
        assertFalse(q.checkAnswer("0"));
        assertFalse(q.checkAnswer("abc"));
        assertFalse(q.checkAnswer(null));
        assertEquals("MC", q.getType());
        assertEquals(Question.DEFAULT_POINTS, q.getPoints());
    }

    @Test
    void trueFalseAcceptsIndexAndWords() {
        Question q = new TrueFalseQuestion("Frage?", false, 50);
        assertTrue(q.checkAnswer("1"));
        assertTrue(q.checkAnswer("falsch"));
        assertFalse(q.checkAnswer("Wahr"));
        assertEquals("TF", q.getType());
        assertEquals(50, q.getPoints());
    }

    @Test
    void estimateMeasuresDistance() {
        EstimateQuestion q = new EstimateQuestion("Jahr?", 1995);
        assertEquals(5, q.getDistance(1990));
        assertEquals(5, q.getDistance(2000));
        assertTrue(q.checkAnswer("1995"));
        assertFalse(q.checkAnswer("abc"));
        assertEquals("1995", q.getCorrectAnswer());
        assertEquals("EST", q.getType());
    }

    @Test
    void invalidQuestionsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new MultipleChoiceQuestion("", List.of("A", "B"), 0));
        assertThrows(IllegalArgumentException.class,
                () -> new MultipleChoiceQuestion("Frage?", List.of("A", "B"), 2));
    }

    @Test
    void playerCollectsPoints() {
        Player player = new Player("  Anna ");
        player.addPoints(100);
        player.addPoints(50);
        assertEquals("Anna", player.getName());
        assertEquals(150, player.getScore());
    }
}
