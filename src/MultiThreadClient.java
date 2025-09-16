import java.util.ArrayList;

public class MultiThreadClient {
    private static final int CLIENT_NUMBER = 1;

    private static ArrayList<Thread> clients = new ArrayList<>();

    public static void main(String[] args) {
        for (int i = 0; i < CLIENT_NUMBER; i++) {
            SocketClient client = new SocketClient();
            Thread t = new Thread(client);
            clients.add(t);
            t.start();
        }
    }
}
