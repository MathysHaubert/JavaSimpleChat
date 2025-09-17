import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashMap;

public class Group implements Serializable {
    public String groupName;

    public transient HashMap<String, ObjectOutputStream> members = new HashMap<>();
}
