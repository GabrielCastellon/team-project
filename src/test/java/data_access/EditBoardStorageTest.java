package data_access;

import entity.Board;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.edit_boards.EditBoardDataAccessInterface.UpdateResult;
import use_case.edit_boards.MoveBoardPinInputData;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EditBoardStorageTest {
    @TempDir Path directory;

    @Test
    void movesOnlyTheSelectedMembershipAndRetriesWithoutDuplicatingIt() {
        Path path = directory.resolve("boards.json");
        var dao = new JsonBoardDataAccessObject(path);
        dao.save(new Board("s", "u", "Source", List.of("keep", "p", "shared")));
        dao.save(new Board("d", "u", "Destination", List.of("shared")));
        dao.save(new Board("third", "u", "Third", List.of("p")));
        dao.save(new Board("foreign", "other", "Private", List.of()));
        assertTrue(dao.movePin(new MoveBoardPinInputData("u", "s", "foreign", "p")).isEmpty());
        assertTrue(dao.movePin(new MoveBoardPinInputData("u", "s", "missing", "p")).isEmpty());
        assertEquals(List.of("keep", "p", "shared"), dao.findByOwnerAndId("u", "s").orElseThrow().getPinIds());
        var move = new MoveBoardPinInputData("u", "s", "d", "p");
        assertTrue(dao.movePin(move).isPresent());
        assertTrue(dao.movePin(move).isPresent());
        assertTrue(dao.movePin(new MoveBoardPinInputData("u", "s", "d", "shared")).isPresent());
        var reopened = new JsonBoardDataAccessObject(path);
        assertEquals(List.of("keep"), reopened.findByOwnerAndId("u", "s").orElseThrow().getPinIds());
        assertEquals(List.of("shared", "p"), reopened.findByOwnerAndId("u", "d").orElseThrow().getPinIds());
        assertEquals(List.of("p"), reopened.findByOwnerAndId("u", "third").orElseThrow().getPinIds());
        assertTrue(reopened.findByOwnerAndId("other", "foreign").orElseThrow().getPinIds().isEmpty());
    }

    @Test
    void updatesOnlyOwnedBoardAndPersistsChanges() {
        Path file = directory.resolve("boards.json");
        var dao = new JsonBoardDataAccessObject(file);
        dao.save(new Board("b1", "u1", "Old", List.of("p0")));
        dao.save(new Board("b2", "u2", "Other", List.of()));
        assertEquals(UpdateResult.UPDATED, dao.updateOwnedBoard("u1", "b1", "New", List.of("p1")));
        var reopened = new JsonBoardDataAccessObject(file);
        var board = reopened.findByOwnerAndId("u1", "b1").orElseThrow();
        assertEquals("New", board.getName());
        assertEquals(List.of("p1"), board.getPinIds());
        assertEquals("Other", reopened.findByOwnerAndId("u2", "b2").orElseThrow().getName());
        assertEquals(UpdateResult.NOT_FOUND, dao.updateOwnedBoard("u2", "b1", "Changed", List.of()));
        assertEquals("New", dao.findByOwnerAndId("u1", "b1").orElseThrow().getName());
    }

    @Test
    void rejectsDuplicateNameButAllowsExistingName() {
        var dao = new JsonBoardDataAccessObject(directory.resolve("boards.json"));
        dao.save(new Board("b1", "u1", "First", List.of()));
        dao.save(new Board("b2", "u1", "Second", List.of()));
        assertEquals(UpdateResult.DUPLICATE_NAME, dao.updateOwnedBoard("u1", "b1", "Second", List.of()));
        assertEquals(UpdateResult.UPDATED, dao.updateOwnedBoard("u1", "b1", "First", List.of("p1")));
        assertEquals("First", dao.findByOwnerAndId("u1", "b1").orElseThrow().getName());
    }
}
