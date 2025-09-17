import java.util.HashMap;

public class GroupManagerSingleton {
    private static final GroupManagerSingleton INSTANCE = new GroupManagerSingleton();

    private HashMap<String, Group> groups = new HashMap<>();

    public HashMap<String, Group> getGroups() {
        return groups;
    }

    private GroupManagerSingleton(){}

    public static synchronized GroupManagerSingleton getInstance() {
        return INSTANCE;
    }
}
