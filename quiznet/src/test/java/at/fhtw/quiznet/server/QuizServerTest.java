package at.fhtw.quiznet.server;

import at.fhtw.quiznet.model.EstimateQuestion;
import at.fhtw.quiznet.model.MultipleChoiceQuestion;
import at.fhtw.quiznet.model.Question;
import at.fhtw.quiznet.model.TrueFalseQuestion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Plays a short game against the real server over TCP. */
class QuizServerTest {

    private QuizServer server;

    @BeforeEach
    void startServer() throws Exception {
        server = new QuizServer(null, 2, 0); // 2 seconds per question, no pause
        server.start(0);                     // any free port
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    /** Small test client: one socket with reader and writer. */
    private class TestClient {
        final Socket socket;
        final BufferedReader in;
        final PrintWriter out;

        TestClient() throws Exception {
            socket = new Socket("localhost", server.getPort());
            socket.setSoTimeout(5000);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        }

        /** Reads lines until one starts with the given type. */
        String waitFor(String type) throws Exception {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith(type + "|") || line.equals(type)) {
                    return line;
                }
            }
            throw new AssertionError("Verbindung beendet, " + type + " nicht erhalten");
        }
    }

    @Test
    void duplicateNameIsRejected() throws Exception {
        TestClient anna = new TestClient();
        anna.out.println("JOIN|Anna");
        assertEquals("WELCOME|Anna", anna.waitFor("WELCOME"));

        TestClient anna2 = new TestClient();
        anna2.out.println("JOIN|anna");
        assertTrue(anna2.waitFor("ERROR").contains("vergeben"));
    }

    @Test
    void fullGameGivesPointsForCorrectAnswers() throws Exception {
        TestClient anna = new TestClient();
        TestClient ben = new TestClient();
        anna.out.println("JOIN|Anna");
        anna.waitFor("WELCOME");
        ben.out.println("JOIN|Ben");
        ben.waitFor("WELCOME");
        while (!anna.waitFor("PLAYERS").contains("Ben")) {
            // wait until Anna sees both players
        }

        List<Question> questions = List.of(
                new MultipleChoiceQuestion("Hauptstadt?", List.of("Wien", "Graz"), 0),
                new TrueFalseQuestion("Java ist eine Insel.", true));
        server.startGame(questions);

        assertEquals("QUESTION|1|MC|2|Hauptstadt?|Wien|Graz", anna.waitFor("QUESTION"));
        ben.waitFor("QUESTION");
        anna.out.println("ANSWER|1|0"); // correct
        ben.out.println("ANSWER|1|1");  // wrong
        String[] annaRound = anna.waitFor("ROUND").split("\\|");
        String[] benRound = ben.waitFor("ROUND").split("\\|");
        int annaPoints = Integer.parseInt(annaRound[2]);
        assertTrue(annaPoints >= 50 && annaPoints <= 100);
        assertEquals("0", benRound[2]);
        assertEquals("Wien", annaRound[3]);
        assertEquals("Anna: " + annaPoints, annaRound[4]);

        anna.waitFor("QUESTION");
        ben.waitFor("QUESTION");
        anna.out.println("ANSWER|2|0");
        ben.out.println("ANSWER|2|0");

        String[] result = ben.waitFor("RESULT").split("\\|");
        assertTrue(result[1].startsWith("Anna: "));
        assertTrue(result[2].startsWith("Ben: "));
    }

    @Test
    void closestEstimateWins() throws Exception {
        TestClient anna = new TestClient();
        TestClient ben = new TestClient();
        anna.out.println("JOIN|Anna");
        anna.waitFor("WELCOME");
        ben.out.println("JOIN|Ben");
        ben.waitFor("PLAYERS");

        server.startGame(List.of(new EstimateQuestion("Jahr?", 1995)));
        assertEquals("QUESTION|1|EST|2|Jahr?", anna.waitFor("QUESTION"));
        ben.waitFor("QUESTION");
        anna.out.println("ANSWER|1|1900");
        ben.out.println("ANSWER|1|1990");

        String[] annaRound = anna.waitFor("ROUND").split("\\|");
        String[] benRound = ben.waitFor("ROUND").split("\\|");
        assertEquals("0", annaRound[2]);
        assertTrue(Integer.parseInt(benRound[2]) >= 50);
        assertEquals("1995", benRound[3]);
    }

    @Test
    void cannotJoinRunningGame() throws Exception {
        TestClient anna = new TestClient();
        anna.out.println("JOIN|Anna");
        anna.waitFor("WELCOME");
        server.startGame(List.of(new TrueFalseQuestion("Frage?", true)));

        TestClient late = new TestClient();
        late.out.println("JOIN|Zu spät");
        assertTrue(late.waitFor("ERROR").contains("läuft bereits"));
    }
}
