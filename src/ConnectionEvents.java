import java.io.IOException;

// что должен уметь тот, кто слушает соединение (и сервер, и клиент)
public interface ConnectionEvents {

    void connected(Connection c);

    void messageReceived(Connection c, String text);

    void disconnected(Connection c);

    void error(Connection c, IOException e);
}
