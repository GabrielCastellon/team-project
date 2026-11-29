package interface_adapter.boards;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BoardsViewModel {
    private BoardsState state = new BoardsState();
    private final List<BoardsViewModelListener> listeners = new ArrayList<>();
    private long accountVersion;
    private boolean deletePending;
    private Consumer<String> createCompletion;

    public void onCreateCompleted(Consumer<String> completion) {
        createCompletion = completion;
    }

    public boolean completeCreate(String error) {
        Consumer<String> completion = createCompletion;
        createCompletion = null;
        if (completion == null) return false;
        completion.accept(error);
        return true;
    }

    public boolean isDeletePending() {
        return deletePending;
    }

    public void setDeletePending(boolean deletePending) {
        this.deletePending = deletePending;
    }

    public long getAccountVersion() {
        return accountVersion;
    }

    public void resetForAccountChange() {
        accountVersion++;
        completeCreate("");
        deletePending = false;
        setState(new BoardsState());
        notifyStateChanged();
    }

    public BoardsState getState() {
        return state;
    }

    public void setState(BoardsState state) {
        this.state = state;
    }

    public void addListener(BoardsViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (BoardsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
