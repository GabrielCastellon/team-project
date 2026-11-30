package use_case.save_pin;

import entity.Pin;

/**
 * DA contract for storage used by Save Pin use case
 */
public interface PinDataAccessInterface {
    /**
     * BR4: duplicate pin
     * Used to check if the owner has already saved a selected photo
     *
     * @param ownerId is the ID of the user
     * @param photoId is the ID of the source photo
     * @return true if a matching pin exists, or false if lookup finds no match
     * @throws IllegalStateException if the stored pin cannot be read
     */
    boolean existsByOwnerAndPhotoId(String ownerId, String photoId);

    /**
     * BR7: store newly created pin before success
     *
     * @param pin is the pin that is being saved
     * @throws IllegalStateException if the pin cannot be saved
     */
    void save(Pin pin);
}
