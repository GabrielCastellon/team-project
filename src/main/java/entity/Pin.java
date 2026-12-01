package entity;

import java.util.List;

import java.util.Objects;

public class Pin {
    private String description;
    private final Photo photo;
    private final String pinId;
    private final String ownerId;
    private String title;
    private List<String> tags;

    /**
     * Creates a pin for given owner and source photo.
     * Pin starts with an empty title, empty description and no tags.
     * @param pinId is the ID of this pin
     * @param ownerId is the ID of user that owns the pin
     * @param photo is the source photo the owner selected
     * @throws NullPointerException if any argument is null
     * @throws IllegalArgumentException if either ID is empty or contains only white spaces
     */
    public Pin(String pinId, String ownerId, Photo photo){
        this.pinId = Objects.requireNonNull(pinId, "pinId is required.");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId is required.");
        if (pinId.isBlank()){ throw new IllegalArgumentException("pinId must not be blank."); }
        if (ownerId.isBlank()){ throw new IllegalArgumentException("ownerId must not be blank."); }
        this.photo = Objects.requireNonNull(photo, "photo is required.");
        this.title = "";
        this.description = "";
        this.tags = List.of();
    }

    public Photo getPhoto(){ return this.photo; }
    public String getDescription(){ return this.description; }
    public String getPinId(){ return this.pinId; }
}
