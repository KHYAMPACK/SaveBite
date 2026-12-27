package savebite.model;

import java.util.EventObject;

/**
 * Event object for data changes.
 */
@Developer(name = "Mert", studentId = "22503239")
public class SaveBiteEvent extends EventObject {

    private static final long serialVersionUID = 1L;

    private final EventType type;
    private final Object item;

    SaveBiteEvent(SaveBiteSystem source, EventType type, Object item) {
        super(source);
        this.type = type;
        this.item = item;
    }

    public EventType getType() {
        return type;
    }

    public Object getItem() {
        return item;
    }
}
