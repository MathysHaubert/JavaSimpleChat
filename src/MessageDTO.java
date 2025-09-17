import java.io.Serializable;
import java.util.UUID;

public class MessageDTO implements Serializable {
    public String from;
    public String to;
    public Object content;
    public MessageTypeEnum type;
}
