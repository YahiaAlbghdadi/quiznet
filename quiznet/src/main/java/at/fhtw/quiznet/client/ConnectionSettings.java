package at.fhtw.quiznet.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import at.fhtw.quiznet.net.Protocol;

public class ConnectionSettings {
    private static final Path FILE_PATH = Path.of("quiznet-client.properties");

    private String host = "127.0.0.1";
    private int port = Protocol.DEFAULT_PORT;
    private String playerName = "";

    // Loads persisted connection details if the properties file exists.
    public void load() throws IOException {
        if (!Files.exists(FILE_PATH)) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(FILE_PATH)) {
            props.load(in);
        }
        host = props.getProperty("host", host);
        playerName = props.getProperty("playerName", playerName);
        String portValue = props.getProperty("port");
        if (portValue != null) {
            try {
                port = Integer.parseInt(portValue.trim());
            } catch (NumberFormatException ignored) {
            }
        }
    }

    // Persists current connection details to disk.
    public void save() throws IOException {
        Properties props = new Properties();
        props.setProperty("host", host);
        props.setProperty("port", String.valueOf(port));
        props.setProperty("playerName", playerName);
        try (OutputStream out = Files.newOutputStream(FILE_PATH)) {
            props.store(out, null);
        }
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
}
