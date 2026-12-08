package common.protocol;

import java.io.Serializable;

/**
 * The only object that travels over OCSF: a message type and its payload.
 * The payload of every type is listed in MessageType.
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final MessageType type;
    private final Object payload;

    public Message(MessageType type, Object payload) {
        this.type = type;
        this.payload = payload;
    }

    public MessageType getType() { return type; }
    public Object getPayload() { return payload; }

    @Override
    public String toString() {
        return type + (payload == null ? "" : " " + payload);
    }
}
