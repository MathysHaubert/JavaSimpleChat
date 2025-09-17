import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.UUID;

public class Main {
    public static UUID SERVER_ID;

    public static void main(String[] args) throws IOException {
        ServerSocket ss = new ServerSocket(8080);
        System.out.println("Server started on port 8080");
        SERVER_ID = UUID.randomUUID();

        createDefaultGroups();

        while (true) {
            Socket clientSocket = ss.accept();
            System.out.println("New client connected: " + clientSocket.getInetAddress());

            Thread clientHandler = new Thread(new ClientHandler(clientSocket));
            clientHandler.start();
        }
    }

    private static void createDefaultGroups() {
        Group group = new Group();
        group.groupName = "general";

        GroupManagerSingleton.getInstance().getGroups().put(group.groupName, group);
    }
}