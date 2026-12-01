package interface_adapter.save_pin;

/**
 * Interface that observer (view) uses
 * Receives notifications when Save Pin view model publishes a new state
 */
public interface SavePinViewModelListener {
    /**
     * Called after view model stores a new state
     * Listener reads that state through {@link SavePinViewModel#getState()}.
     */
    void stateChanged();
}


