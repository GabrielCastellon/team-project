package use_case.save_pin;

/**
 * Interface gives controller a way to submit Save pin request to interactor
 */
public interface SavePinInputBoundary {
    /**
     * Request that the selected photo be saved for its owner
     * Outcome is reported through {@link SavePinOutputBoundary}
     * @param inputData contains the owner ID and photo owner selects
     */
    void execute(SavePinInputData inputData);
}

