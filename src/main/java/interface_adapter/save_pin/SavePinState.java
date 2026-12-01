package interface_adapter.save_pin;

/**
 * Part 3: describes the resulting state of a Save Pin request for display in Discovery.
 * A first save includes the source photo ID and the new Pin ID.
 * An already saved photo has a photo ID and a null pin ID. Both have {@code saved} set to true.
 * But a failed save would have {@code saved} set to false and both IDs set to {@code null}.
 * Message is user-facing to display save status.
 * The presenter updates the view model with a display state.
 */
public class SavePinState {
    private final String photoId;
    private final String pinId;
    private final boolean saved;
    private final String message;

    public SavePinState(String photoId, String pinId, boolean saved, String message){
        this.photoId = photoId;
        this.pinId = pinId;
        this.saved = saved;
        this.message = message;
    }

    public String getPhotoId(){
        return photoId;
    }
    public String getPinId() {
        return pinId;
    }

    public boolean isSaved() {
        return saved;
    }

    public String getMessage() {
        return message;
    }

}
