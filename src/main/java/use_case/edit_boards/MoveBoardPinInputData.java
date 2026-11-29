package use_case.edit_boards;

public record MoveBoardPinInputData(String userId, String sourceId, String destinationId, String pinId) { }
