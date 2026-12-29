import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// одно TCP-соединение: в отдельном потоке читает строки и отдает их слушателю
public class Connection {
    private final Socket socket;
    private final ConnectionEvents events;
    private final BufferedReader reader;
    private final PrintWriter writer;
    private final Thread readThread;

    // для клиента: подключаемся к серверу по ip и порту
    public Connection(ConnectionEvents events, String ip, int port) throws IOException {
        this(events, new Socket(ip, port));
    }

    // для сервера: сокет уже есть (его вернул accept)
    public Connection(ConnectionEvents events, Socket socket) throws IOException {
        this.events = events;
        this.socket = socket;
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));

        readThread = new Thread(this::readLoop);
        readThread.start();
    }

    private void readLoop() {
        try {
            events.connected(this);
            String line;
            // readLine вернет null, когда собеседник отключится
            while (!readThread.isInterrupted() && (line = reader.readLine()) != null) {
                events.messageReceived(this, line);
            }
        } catch (IOException e) {
            events.error(this, e);
        } finally {
            events.disconnected(this);
        }
    }

    public synchronized void send(String text) {
        writer.print(text + "\r\n");
        writer.flush();
        if (writer.checkError()) {
            events.error(this, new IOException("не удалось отправить сообщение"));
            close();
        }
    }

    public synchronized void close() {
        readThread.interrupt();
        try {
            socket.close();
        } catch (IOException e) {
            events.error(this, e);
        }
    }

    @Override
    public String toString() {
        return socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
    }
}
