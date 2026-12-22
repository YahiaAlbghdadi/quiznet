package at.fhtw.quiznet.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for the time-based points. */
class PointsCalculatorTest {

    private final PointsCalculator calculator = new PointsCalculator();

    @Test
    void fasterAnswersGiveMorePoints() {
        assertEquals(100, calculator.calculate(100, 0, 20000));
        assertEquals(75, calculator.calculate(100, 10000, 20000));
        assertEquals(50, calculator.calculate(100, 20000, 20000));
    }

    @Test
    void lateAnswerStillGivesHalf() {
        assertEquals(50, calculator.calculate(100, 20050, 20000));
    }
}
