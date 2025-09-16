import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientManagerSingleton {

    private static final ClientManagerSingleton INSTANCE = new ClientManagerSingleton();

    private static final UUID SERVER_ID = UUID.randomUUID();


    private final Map<String, Socket> clients = new HashMap<>();
    private final Map<String, ObjectInputStream> inputs = new HashMap<>();
    private final Map<String, ObjectOutputStream> outputs = new HashMap<>();

    private ClientManagerSingleton() {
    }

    public static ClientManagerSingleton getInstance() {
        return INSTANCE;
    }

    public static UUID getServerUuid() {
        return SERVER_ID;
    }

    public Map<String, Socket> getClients() {
        return clients;
    }

    public Map<String, ObjectInputStream> getInputs() {
        return inputs;
    }

    public Map<String, ObjectOutputStream> getOutputs() {
        return outputs;
    }
}