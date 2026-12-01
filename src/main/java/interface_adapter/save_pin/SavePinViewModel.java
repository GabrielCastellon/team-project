package interface_adapter.save_pin;

import java.util.ArrayList;
import java.util.List;

/**
 * Part 3: stores current pin state and listeners asking about change before Discover shows 'saved'
 *
 */
public class SavePinViewModel {
    private SavePinState state;
    private final List<SavePinViewModelListener> listeners = new ArrayList<>();

    /**
     * View (discover) reads viewModel.getState() for latest save pin result.
     *
     * @return the current state, or {@code null} before first update
     */
    public SavePinState getState(){
        return state;
    }

    /**
     * Registers a listener for future state updates
     * @param listener is the listener to notify
     */
    public void addListener(SavePinViewModelListener listener){
        listeners.add(listener);
    }

    /**
     * Stores new pin state and calls stateChanged() on each listener (observer pattern)
     * A listener can read the new state by calling {@link #getState()}
     * subject is view model and observer is view object
     *
     * @param state is the Save Pin result to publish
     */
    public void setState(SavePinState state){
        this.state = state; //replaces view model's previous snapshot with presenter supplied state
        for (SavePinViewModelListener listener: listeners){
            listener.stateChanged(); //refers to view implementation; viewmodel only needs interface
        }
    }
}
