package view;

import interface_adapter.edit_boards.EditBoardEditorState.PinChoice;
import interface_adapter.view_pins.ViewPinsPresenter.PinCard;
import java.awt.Component;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardPinCardsTest {
    @Test
    void pencilEditsTheFilteredPinByIdEvenWhenPinsShareAPhoto() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<String> edited = new ArrayList<>();
            PinsView gallery = new PinsView(url -> new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB),
                    true, pin -> edited.add(pin.pinId()));
            gallery.showPins(List.of(new PinCard("Trees", "same-image", "Artist", "first"),
                    new PinCard("Lake", "same-image", "Artist", "second")));
            assertEquals(1, gallery.filterPins("Lake"));
            JScrollPane scroll = (JScrollPane) gallery.getComponent(0);
            JList<?> list = (JList<?>) scroll.getViewport().getView();
            list.setSize(420, 260);
            Rectangle cell = list.getCellBounds(0, 0);
            click(list, cell.x + 20, cell.y + 20);
            click(list, cell.x + 164, cell.y + 139);
            click(list, cell.x + 366, cell.y + 139);
            assertEquals(List.of("second"), edited);
        });
    }

    @Test
    void pickerOffersEachAvailablePinOnceAndRestoresDraftSelection() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<PinChoice> pins = IntStream.range(0, 12).mapToObj(i ->
                    new PinChoice("p" + i, "A long photo description ".repeat(12), "image", "Artist")).toList();
            BoardPinPicker picker = new BoardPinPicker(pins, List.of("p0"), List.of("p0", "p2"), null);
            JScrollPane scroll = (JScrollPane) picker.getComponent(0);
            JPanel wrapper = (JPanel) scroll.getViewport().getView();
            JPanel grid = (JPanel) wrapper.getComponent(0);
            assertEquals(11, grid.getComponentCount());
            assertTrue(grid.getPreferredSize().height > scroll.getPreferredSize().height);
            assertTrue(grid.getPreferredSize().width < scroll.getPreferredSize().width);
            assertEquals(List.of("p2"), picker.selectedIds());
            ((JToggleButton) grid.getComponent(0)).doClick();
            assertEquals(List.of("p1", "p2"), picker.selectedIds());
            ((JToggleButton) grid.getComponent(1)).doClick();
            assertEquals(List.of("p1"), picker.selectedIds());
        });
    }

    private static void click(Component target, int x, int y) {
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_CLICKED, 0, 0, x, y, 1,
                false, MouseEvent.BUTTON1));
    }
}
