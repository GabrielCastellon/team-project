package use_case.view_pins;

import entity.Pin;
import java.util.List;

/**
 *Defines contract for interface accessing a user's saved pins.
 */
public interface ViewPinsDataAccessInterface {
    /**
     * Finds the pins saved by specified owner.
     *
     * @param ownerId is the ID of the user
     * @return the owner's saved pins, or an empty list if none match
     * @throws IllegalStateException if the stored pin data is not readable or invalid
     */
    List<Pin> findByOwnerId(String ownerId);
}
