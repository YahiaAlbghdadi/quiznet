package at.fhtw.quiznet.net;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that every message survives encode() -> parse() and that bad lines are rejected. */
class MessageParserTest {

    private final MessageParser parser = new MessageParser();

    @Test
    void joinMessage() {
        String line = new JoinMessage("Anna").encode();
        assertEquals("JOIN|Anna", line);
        assertEquals("Anna", ((JoinMessage) parser.parse(line)).getPlayerName());
    }

    @Test
    void answerMessage() {
        String line = new AnswerMessage(3, 1).encode();
        assertEquals("ANSWER|3|1", line);
        AnswerMessage parsed = (AnswerMessage) parser.parse(line);
        assertEquals(3, parsed.getQuestionNr());
        assertEquals(1, parsed.getAnswer());
    }

    @Test
    void questionMessage() {
        String line = new QuestionMessage(2, "MC", 20, "Hauptstadt?", List.of("Wien", "Graz", "Linz")).encode();
        assertEquals("QUESTION|2|MC|20|Hauptstadt?|Wien|Graz|Linz", line);
        QuestionMessage parsed = (QuestionMessage) parser.parse(line);
        assertEquals(2, parsed.getQuestionNr());
        assertEquals("Hauptstadt?", parsed.getText());
        assertEquals(List.of("Wien", "Graz", "Linz"), parsed.getOptions());
    }

    @Test
    void estimateQuestionHasNoOptions() {
        String line = new QuestionMessage(1, "EST", 15, "Jahr?", List.of()).encode();
        assertEquals("QUESTION|1|EST|15|Jahr?", line);
        QuestionMessage parsed = (QuestionMessage) parser.parse(line);
        assertEquals("EST", parsed.getQuestionType());
        assertEquals(15, parsed.getSeconds());
        assertTrue(parsed.getOptions().isEmpty());
    }

    @Test
    void roundMessage() {
        String line = new RoundMessage(2, 87, "Wien", List.of("Anna: 87", "Ben: 0")).encode();
        assertEquals("ROUND|2|87|Wien|Anna: 87|Ben: 0", line);
        RoundMessage parsed = (RoundMessage) parser.parse(line);
        assertEquals(87, parsed.getPoints());
        assertEquals("Wien", parsed.getCorrectAnswer());
        assertEquals(List.of("Anna: 87", "Ben: 0"), parsed.getRankings());
    }

    @Test
    void playersWelcomeErrorAndResult() {
        assertEquals(List.of("Anna", "Ben"),
                ((PlayersMessage) parser.parse("PLAYERS|Anna|Ben")).getPlayerNames());
        assertEquals("Anna", ((WelcomeMessage) parser.parse("WELCOME|Anna")).getPlayerName());
        assertEquals("Name taken", ((ErrorMessage) parser.parse("ERROR|Name taken")).getText());
        assertEquals(List.of("Anna: 200", "Ben: 100"),
                ((ResultMessage) parser.parse("RESULT|Anna: 200|Ben: 100")).getRankings());
    }

    @Test
    void emptyLobbyGivesEmptyList() {
        assertTrue(((PlayersMessage) parser.parse("PLAYERS|")).getPlayerNames().isEmpty());
    }

    @Test
    void invalidLinesThrow() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("HELLO|x"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("ANSWER|abc|1"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("JOIN"));
        assertThrows(IllegalArgumentException.class, () -> parser.parse("QUESTION|1|MC|20|Only one option|A"));
    }
}
