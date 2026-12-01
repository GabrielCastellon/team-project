package use_case.save_pin;

/**
 * Defines contract for reporting the outcomes of a save pin request to the presenter
 */
public interface SavePinOutputBoundary {
    /**
     * Reports that a new pin was successfully stored.
     * @param outputData contains the new pin ID and ID of the source photo
     */
    void prepareSuccessView(SavePinOutputData outputData);

    /**
     * Reports that the owner had already saved this photo before
     * @param photoId is the ID of the source photo that the user tried to save again
     */
    void prepareAlreadySavedView(String photoId);

    /**
     * Reports the failed save request
     * @param message is a user message for the failure
     */
    void prepareFailView(String message);
}
