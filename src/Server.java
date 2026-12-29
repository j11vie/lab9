import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;

// сервер чата: принимает клиентов и пересылает каждое сообщение всем
public class Server implements ConnectionEvents {

    static final int PORT = 8189;

    private final List<Connection> clients = new ArrayList<>();

    public static void main(String[] args) {
        new Server().start();
    }

    void start() {
        System.out.println("Сервер запущен на порту " + PORT + ", ждем подключений...");
        try (ServerSocket server = new ServerSocket(PORT)) {
            while (true) {
                try {
                    new Connection(this, server.accept());
                } catch (IOException e) {
                    System.out.println("Ошибка подключения: " + e);
                }
            }
        } catch (IOException e) {
            System.out.println("Не получилось запустить сервер: " + e.getMessage());
        }
    }

    // рассылка сообщения всем подключенным
    private void broadcast(String text) {
        System.out.println(text);
        for (Connection c : clients) {
            c.send(text);
        }
    }

    @Override
    public synchronized void connected(Connection c) {
        clients.add(c);
        broadcast("Подключился новый участник: " + c);
    }

    @Override
    public synchronized void messageReceived(Connection c, String text) {
        broadcast(text);
    }

    @Override
    public synchronized void disconnected(Connection c) {
        clients.remove(c);
        broadcast("Участник отключился: " + c);
    }

    @Override
    public void error(Connection c, IOException e) {
        System.out.println("Ошибка соединения " + c + ": " + e.getMessage());
    }
}
