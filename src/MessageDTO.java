import java.io.Serializable;
import java.util.UUID;

public class MessageDTO implements Serializable {
    public UUID from;
    public UUID to;
    public String content;
    public MessageTypeEnum type;
}
