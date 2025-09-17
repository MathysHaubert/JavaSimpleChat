import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private ObjectInputStream in;
    private ObjectOutputStream out;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        try {
            this.out = new ObjectOutputStream(clientSocket.getOutputStream());
            out.flush();
            this.in = new ObjectInputStream(clientSocket.getInputStream());
        } catch (IOException e) {
            System.err.println("Error setting up streams: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            MessageDTO identificationMessage = (MessageDTO) in.readObject();
            if (MessageTypeEnum.IDENTIFICATION.equals(identificationMessage.type)) {
                System.out.println("Client identified with ID: " + identificationMessage.from);

                ClientManagerSingleton singleton = ClientManagerSingleton.getInstance();
                singleton.getClients().put(identificationMessage.from.toString(),clientSocket);
                singleton.getOutputs().put(identificationMessage.from.toString(), out);
                singleton.getInputs().put(identificationMessage.from.toString(), in);

                MessageDTO id = new MessageDTO();
                id.type = MessageTypeEnum.IDENTIFICATION;
                id.from = ClientManagerSingleton.getServerUuid().toString();
                id.to = identificationMessage.from.toString();
                id.content = GroupManagerSingleton.getInstance().getGroups();
                synchronized (out) { // Not sur about how this works
                    out.writeObject(id);
                    out.flush();
                }
            }

            while (true) {
                MessageDTO message = (MessageDTO) in.readObject();

                if (message.to.toString().equals(ClientManagerSingleton.getServerUuid().toString())) {
                    System.out.println(message.content);
                } else if (
                        ClientManagerSingleton
                                .getInstance()
                                .getClients()
                                .containsKey(message.to.toString())
                ) {
                    ObjectOutputStream targetOut = ClientManagerSingleton.getInstance()
                            .getOutputs()
                            .get(message.to.toString());

                    if (targetOut != null) {
                        synchronized (targetOut) {
                            targetOut.writeObject(message);
                            targetOut.flush();
                        }
                    } else {
                        System.err.println("Target client not found: " + message.to.toString());
                    }
                } else if (GroupManagerSingleton
                        .getInstance()
                        .getGroups()
                        .containsKey(message.to)) {
                    HashMap members = GroupManagerSingleton
                            .getInstance()
                            .getGroups()
                            .get(message.to)
                            .members;
                    if (!members.containsKey(message.from)) {
                        members.put(message.from,out);
                    }
                    for (Object value: members
                            .values()) {
                        ObjectOutputStream out = (ObjectOutputStream) value;
                        out.writeObject(message);
                        out.flush();
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Client disconnected: " + clientSocket.getInetAddress() + " | Error: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Received unknown object type.");
        } finally {
            try {
                ClientManagerSingleton singleton = ClientManagerSingleton.getInstance();
                singleton.getClients().values().remove(clientSocket);
                singleton.getOutputs().values().remove(out);
                singleton.getInputs().values().remove(in);
            } catch (Exception e) {
                System.err.println("Error during cleanup: " + e.getMessage());
            }

            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (clientSocket != null) clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
}