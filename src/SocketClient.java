import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Scanner;
import java.util.UUID;

public class SocketClient implements Runnable {

    private static final int HTTP_PORT = 8080;
    private static final String HOST = "localhost";
    private static final int MAX_RETRIES = 5;
    private static final int TIMEOUT_MS = 5000;

    private static UUID SERVER_ID;

    public static void main(String[] args) throws IOException {
        int retries = 0;
        boolean connected = false;

        UUID uuid = UUID.randomUUID();
        System.out.println(uuid.toString());

        while (retries < MAX_RETRIES && !connected) {
            try (Socket s = new Socket(HOST, HTTP_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

                connected = true;

                MessageDTO id = new MessageDTO();
                id.type = MessageTypeEnum.IDENTIFICATION;
                id.from = uuid;
                // No id.to because serveur is unknow at this state
                out.writeObject(id);
                out.flush();

                new Thread(() -> {
                    while (true) {
                        try {
                            MessageDTO message = (MessageDTO) in.readObject();
                            if (MessageTypeEnum.IDENTIFICATION.equals(message.type)) {
                                SERVER_ID = message.from;
                                System.out.println("Connected to server: " + SERVER_ID);
                            } else {
                                System.out.println("Received: " + message.content);
                            }
                        } catch (IOException | ClassNotFoundException e) {
                            System.err.println("Connection lost or error reading message: " + e.getMessage());
                            break;
                        }
                    }
                }).start();

                while (SERVER_ID == null) {
                    Thread.sleep(100);
                }

                Scanner scanner = new Scanner(System.in);
                System.out.println("Destination (empty for server): ");
                String toString = scanner.nextLine();
                UUID to;
                if (toString.isEmpty() || toString.isBlank()) {
                    to = SERVER_ID;
                } else {
                    try {
                        to = UUID.fromString(toString);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid UUID, sending to server instead.");
                        to = SERVER_ID;
                    }
                }

                while (true) {
                    System.out.println("Message: ");
                    String message = scanner.nextLine();
                    MessageDTO mess = new MessageDTO();
                    mess.to = to;
                    mess.from = uuid;
                    mess.content = message;
                    mess.type = MessageTypeEnum.MESSAGE;
                    out.writeObject(mess);
                    out.flush();
                }
            } catch (SocketTimeoutException e) {
                System.out.println("Connection attempt timed out. Retrying...");
                retries++;
            } catch (IOException e) {
                System.out.println("Could not connect to server. Retrying... (Error: " + e.getMessage() + ")");
                retries++;
            } catch (InterruptedException e) {
                System.err.println("Thread interrupted: " + e.getMessage());
                retries++;
            }
        }

        if (!connected) {
            System.out.println("Failed to connect to the server after " + MAX_RETRIES + " attempts. Exiting.");
        }
    }

    @Override
    public void run() {
        String[] args = new String[]{};
        try {
            main(args);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}