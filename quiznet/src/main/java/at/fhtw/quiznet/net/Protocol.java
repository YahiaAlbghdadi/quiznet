package at.fhtw.quiznet.net;

/**
 * Shared protocol constants. One message per line, fields separated by ';', list items by '|'.
 *
 * Client -> Server
 *   JOIN;name                                          join the lobby
 *   ANSWER;questionNr;answer                           answer (MC/TF: option index)
 * Server -> Client
 *   WELCOME;name                                       join accepted
 *   ERROR;text                                         e.g. name taken, game already running
 *   PLAYERS;name1|name2|...                            lobby changed
 *   QUESTION;nr;total;type;seconds;text;opt1|opt2|...  next question (nr starts at 1)
 *   RESULT;nr;correctIndex;name=score|...              after each question, best first
 *   END;name=score|name=score|...                      final ranking, best first
 */
public final class Protocol {

    public static final int DEFAULT_PORT = 5555;
    public static final String SEPARATOR = ";";

    public static final String JOIN = "JOIN";
    public static final String ANSWER = "ANSWER";

    public static final String WELCOME = "WELCOME";
    public static final String ERROR = "ERROR";
    public static final String PLAYERS = "PLAYERS";
    public static final String QUESTION = "QUESTION";
    public static final String RESULT = "RESULT";
    public static final String END = "END";

    private Protocol() {
    }

    /** Removes characters that would break the message format. */
    public static String clean(String value) {
        return value.replace(";", ",").replace("|", "/").replace("=", "-").replace("\n", " ").trim();
    }
}
