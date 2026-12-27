package savebite.model;

/**
 * Listener interface for SaveBiteEvent.
 */
@Developer(name = "Mert", studentId = "22503239")
public interface SaveBiteListener {

    /**
     * Called when the data changes.
     *
     * @param event the event
     */
    void onDataChanged(SaveBiteEvent event);
}
