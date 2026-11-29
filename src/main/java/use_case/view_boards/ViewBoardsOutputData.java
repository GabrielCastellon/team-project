package use_case.view_boards;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

public class ViewBoardsOutputData {
    private final Map<String, String> boards;

    private final Map<String, List<String>> covers;
    private final Map<String, Integer> pinCounts;

    public ViewBoardsOutputData(Map<String, String> boards) {
        this(boards, Map.of());
    }

    public ViewBoardsOutputData(Map<String, String> boards, Map<String, Integer> pinCounts) {
        this(boards, pinCounts, Map.of());
    }

    public ViewBoardsOutputData(Map<String, String> boards, Map<String, Integer> pinCounts,
                                Map<String, List<String>> covers) {
        this.covers = new LinkedHashMap<>();
        covers.forEach((id, urls) -> this.covers.put(id, List.copyOf(urls)));
        this.pinCounts = Map.copyOf(pinCounts);
        this.boards = Collections.unmodifiableMap(new LinkedHashMap<>(boards));
    }

    public List<String> coverUrls(String id) {
        return covers.getOrDefault(id, List.of());
    }

    public int getPinCount(String boardId) {
        return pinCounts.getOrDefault(boardId, 0);
    }

    public Map<String, String> getBoards() {
        return boards;
    }
}
