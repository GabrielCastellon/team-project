package use_case.view_boards;

import entity.Board;
import entity.Pin;
import use_case.view_pins.ViewPinsDataAccessInterface;
import java.util.HashMap;
import java.util.Objects;

import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ViewBoardsInteractor implements ViewBoardsInputBoundary {
    private final ViewBoardsDataAccessInterface boardDAO;
    private final ViewPinsDataAccessInterface pins;
    private final ViewBoardsOutputBoundary outputBoundary;

    public ViewBoardsInteractor(ViewBoardsDataAccessInterface boardDAO,
                                ViewBoardsOutputBoundary outputBoundary) {
        this(boardDAO, owner -> List.of(), outputBoundary);
    }

    public ViewBoardsInteractor(ViewBoardsDataAccessInterface boardDAO, ViewPinsDataAccessInterface pins,
                                ViewBoardsOutputBoundary outputBoundary) {
        this.pins = pins;
        this.boardDAO = boardDAO;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(ViewBoardsInputData inputData) {
        List<Board> boards;
        try {
            boards = boardDAO.findByUserId(inputData.getUserId());
        } catch (UncheckedIOException e) {
            outputBoundary.prepareFailView("Could not load your boards.");
            return;
        }

        Map<String, String> boardNamesById = new LinkedHashMap<>();
        Map<String, Integer> pinCounts = new LinkedHashMap<>();
        Map<String, List<String>> covers = new LinkedHashMap<>();
        Map<String, String> urls = new HashMap<>();
        if (boards.stream().anyMatch(board -> !board.getPinIds().isEmpty())) {
            try {
                for (Pin pin : pins.findByOwnerId(inputData.getUserId())) {
                    urls.put(pin.getPinId(), pin.getPhoto().imageUrl());
                }
            } catch (IllegalStateException unavailable) {
                // Board names and membership counts remain available when previews cannot be read.
            }
        }
        for (Board board : boards) {
            covers.put(board.getId(), board.getPinIds().stream().map(urls::get)
                    .filter(Objects::nonNull).filter(url -> !url.isBlank()).limit(3).toList());
            boardNamesById.put(board.getId(), board.getName());
            pinCounts.put(board.getId(), board.getPinIds().size());
        }

        outputBoundary.prepareSuccessView(new ViewBoardsOutputData(boardNamesById, pinCounts, covers));
    }
}
