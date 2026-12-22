package at.fhtw.quiznet.net;

/**
 * Shared protocol between server and client. One message per line (UTF-8),
 * all fields separated by '|'. Names and texts must therefore not contain '|'.
 *
 * Client -> Server
 *   JOIN|name                               join the lobby
 *   ANSWER|questionNr|answer                answer to question nr
 *                                           (MC/TF: option index, EST: guessed number)
 *
 * Server -> Client
 *   WELCOME|name                            join accepted
 *   ERROR|text                              e.g. name already taken, game already running
 *   PLAYERS|name1|name2|...                 current players in the lobby
 *   QUESTION|nr|type|seconds|text[|option1|option2|option3|option4]
 *                                           next question (nr starts at 1),
 *                                           2 to 4 options for MC/TF, none for EST
 *   ROUND|nr|points|correctAnswer|Anna: 200|Ben: 100|...
 *                                           after each question: points of this player,
 *                                           correct answer, current ranking
 *   RESULT|Anna: 200|Ben: 100|...           final ranking, best first
 */
public final class Protocol {

    public static final int DEFAULT_PORT = 5000;

    public static final String SEPARATOR = "|";
    /** For String.split(), because '|' has a special meaning in regular expressions. */
    public static final String SEPARATOR_REGEX = "\\|";

    // Client -> Server
    public static final String JOIN = "JOIN";
    public static final String ANSWER = "ANSWER";

    // Server -> Client
    public static final String WELCOME = "WELCOME";
    public static final String ERROR = "ERROR";
    public static final String PLAYERS = "PLAYERS";
    public static final String QUESTION = "QUESTION";
    public static final String ROUND = "ROUND";
    public static final String RESULT = "RESULT";

    private Protocol() {
    }

    /** Removes characters that would break the message format. */
    public static String clean(String value) {
        return value.replace("|", "/").replace("\n", " ").trim();
    }
}
