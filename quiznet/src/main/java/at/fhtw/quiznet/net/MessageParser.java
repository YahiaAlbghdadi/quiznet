package at.fhtw.quiznet.net;

public class MessageParser {
    public Message parse(String rawLine) {
        if (rawLine == null || rawLine.isBlank()) {
            throw new IllegalArgumentException("Empty message.");
        }
        String[] parts = rawLine.split("\\|", 2);
        String type = parts[0].trim();
        String payload = parts.length > 1 ? parts[1] : "";

        return switch (type) {
            case "JOIN" -> new JoinMessage(payload);
            case "ANSWER" -> new AnswerMessage(payload);
            case "QUESTION" -> new QuestionMessage(payload);
            case "RESULT" -> new ResultMessage(payload);
            default -> throw new IllegalArgumentException("Unknown message type: " + type);
        };
    }
}