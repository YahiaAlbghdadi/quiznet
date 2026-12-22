package at.fhtw.quiznet.net;

import java.util.ArrayList;
import java.util.List;

/** Turns a received line back into the matching Message object. */
public class MessageParser {

    /** @throws IllegalArgumentException if the line is not a valid message */
    public Message parse(String rawLine) {
        if (rawLine == null || rawLine.isBlank()) {
            throw new IllegalArgumentException("Empty message.");
        }
        String[] parts = rawLine.split(Protocol.SEPARATOR_REGEX, -1);
        String type = parts[0].trim();

        if (type.equals(Protocol.JOIN)) {
            checkFieldCount(parts, 2);
            return new JoinMessage(parts[1]);
        } else if (type.equals(Protocol.ANSWER)) {
            checkFieldCount(parts, 3);
            return new AnswerMessage(toNumber(parts[1]), toNumber(parts[2]));
        } else if (type.equals(Protocol.WELCOME)) {
            checkFieldCount(parts, 2);
            return new WelcomeMessage(parts[1]);
        } else if (type.equals(Protocol.ERROR)) {
            checkFieldCount(parts, 2);
            return new ErrorMessage(parts[1]);
        } else if (type.equals(Protocol.PLAYERS)) {
            return new PlayersMessage(listFrom(parts, 1));
        } else if (type.equals(Protocol.QUESTION)) {
            return parseQuestion(parts);
        } else if (type.equals(Protocol.ROUND)) {
            if (parts.length < 4) {
                throw new IllegalArgumentException("ROUND needs at least 4 fields, got " + parts.length);
            }
            return new RoundMessage(toNumber(parts[1]), toNumber(parts[2]), parts[3], listFrom(parts, 4));
        } else if (type.equals(Protocol.RESULT)) {
            return new ResultMessage(listFrom(parts, 1));
        } else {
            throw new IllegalArgumentException("Unknown message type: " + type);
        }
    }

    private QuestionMessage parseQuestion(String[] parts) {
        if (parts.length < 5) {
            throw new IllegalArgumentException("QUESTION needs at least 5 fields, got " + parts.length);
        }
        String questionType = parts[2];
        List<String> options = listFrom(parts, 5);
        if (questionType.equals("EST")) {
            if (!options.isEmpty()) {
                throw new IllegalArgumentException("EST questions have no options");
            }
        } else if (options.size() < 2 || options.size() > 4) {
            throw new IllegalArgumentException("QUESTION needs 2 to 4 options, got " + options.size());
        }
        return new QuestionMessage(toNumber(parts[1]), questionType, toNumber(parts[3]), parts[4], options);
    }

    private void checkFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(parts[0] + " needs " + expected + " fields, got " + parts.length);
        }
    }

    private int toNumber(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + value);
        }
    }

    /** All fields from index start to the end, empty fields are skipped. */
    private List<String> listFrom(String[] parts, int start) {
        List<String> list = new ArrayList<>();
        for (int i = start; i < parts.length; i++) {
            if (!parts[i].isBlank()) {
                list.add(parts[i].trim());
            }
        }
        return list;
    }
}
