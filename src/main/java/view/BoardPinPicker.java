package view;

import interface_adapter.discovery.DiscoveryPresenter.ThumbnailLoader;
import interface_adapter.edit_boards.EditBoardEditorState.PinChoice;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** A width-tracking, vertically scrollable picker for saved pins. */
final class BoardPinPicker extends JPanel {
    private final Map<String, JToggleButton> choices = new LinkedHashMap<>();

    private SwingWorker<Void, Map.Entry<Tile, BufferedImage>> previews;

    BoardPinPicker(List<PinChoice> pins, List<String> original, List<String> draft, ThumbnailLoader loader) {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        List<PinChoice> available = pins.stream().filter(pin -> !original.contains(pin.pinId())).toList();
        if (available.isEmpty()) {
            JLabel empty = new JLabel(pins.isEmpty() ? "Save photos in Discovery to add them here."
                    : "All your saved pins are already on this board.", SwingConstants.CENTER);
            empty.setFont(PhotofyTheme.BODY);
            empty.setPreferredSize(new Dimension(450, 100));
            add(empty);
            return;
        }
        JPanel grid = new JPanel(new GridLayout(0, 3, 12, 12));
        grid.setBackground(Color.WHITE);
        Map<Tile, String> urls = new LinkedHashMap<>();
        for (PinChoice pin : available) {
            Tile tile = new Tile(pin);
            urls.put(tile, pin.imageUrl());
            tile.setSelected(draft.contains(pin.pinId()));
            choices.put(pin.pinId(), tile);
            grid.add(tile);
        }
        // GridLayout with zero rows keeps three equal columns, even for the last short row.
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(grid, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(top, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setUI(new PickerScrollBarUI());
        bar.setBorder(null);
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(16, 0));
        bar.setUnitIncrement(26);
        scroll.setPreferredSize(new Dimension(590, Math.min(grid.getPreferredSize().height, 365)));
        add(scroll);
        if (loader != null) loadPreviews(urls, loader);
    }

    private static final class PickerScrollBarUI extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int orientation) { return spacer(); }
        @Override protected JButton createIncreaseButton(int orientation) { return spacer(); }

        private JButton spacer() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setFocusable(false);
            return button;
        }

        @Override protected Dimension getMinimumThumbSize() { return new Dimension(16, 32); }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
            g.setColor(c.getBackground());
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override protected void paintThumb(Graphics graphics, JComponent c, Rectangle bounds) {
            if (bounds.isEmpty()) return;
            boolean active = isDragging || isThumbRollover() || c.isFocusOwner();
            int width = active ? 8 : 6;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(active ? new Color(103, 100, 96) : new Color(145, 142, 138));
            g.fillRoundRect(bounds.x + (bounds.width - width) / 2, bounds.y + 2,
                    width, bounds.height - 4, width, width);
            g.dispose();
        }
    }

    private void loadPreviews(Map<Tile, String> urls, ThumbnailLoader loader) {
        previews = new SwingWorker<>() {
            @Override protected Void doInBackground() {
                for (var entry : urls.entrySet()) {
                    if (isCancelled()) break;
                    try {
                        BufferedImage image = loader.load(entry.getValue());
                        if (image != null) publish(Map.entry(entry.getKey(), image));
                    } catch (Exception unavailable) {
                        // Titles and selection stay available when a preview fails.
                    }
                }
                return null;
            }

            @Override protected void process(List<Map.Entry<Tile, BufferedImage>> ready) {
                if (isCancelled()) return;
                ready.forEach(entry -> {
                    entry.getKey().image = entry.getValue();
                    entry.getKey().repaint();
                });
            }
        };
        previews.execute();
    }

    @Override public void removeNotify() {
        if (previews != null) previews.cancel(true);
        super.removeNotify();
    }

    List<String> selectedIds() {
        return choices.entrySet().stream().filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey).toList();
    }

    void onSelectionChanged(Runnable update) {
        choices.values().forEach(tile -> tile.addItemListener(event -> update.run()));
        update.run();
    }

    private static final class Tile extends JToggleButton {
        private BufferedImage image;
        private final String title;

        Tile(PinChoice pin) {
            title = pin.description() == null || pin.description().isBlank() ? "Untitled pin" : pin.description();
            setToolTipText(title);
            getAccessibleContext().setAccessibleName(title);
            setPreferredSize(new Dimension(154, 173));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(PhotofyTheme.BUTTON);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth() - 4;
            int height = getHeight() - 31;
            Shape frame = new RoundRectangle2D.Float(2, 2, width, height, 22, 22);
            Graphics2D photo = (Graphics2D) g.create();
            photo.clip(frame);
            photo.setColor(new Color(233, 230, 227));
            photo.fill(frame);
            BoardArtwork.fill(photo, image, 2, 2, width, height);
            if (isSelected() || getModel().isRollover()) {
                photo.setColor(new Color(0, 0, 0, isSelected() ? 52 : 25));
                photo.fill(frame);
            }
            photo.dispose();

            if (isSelected() || isFocusOwner()) {
                g.setColor(isSelected() ? PhotofyTheme.RED : PhotofyTheme.TEXT);
                g.setStroke(new BasicStroke(3));
                g.draw(frame);
            }
            int x = getWidth() - 35;
            g.setColor(isSelected() ? PhotofyTheme.RED : Color.WHITE);
            g.fillOval(x, 10, 24, 24);
            g.setColor(isSelected() ? Color.WHITE : PhotofyTheme.TEXT);
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (isSelected()) {
                g.drawLine(x + 6, 22, x + 10, 26);
                g.drawLine(x + 10, 26, x + 18, 17);
            } else {
                g.drawLine(x + 7, 22, x + 17, 22);
                g.drawLine(x + 12, 17, x + 12, 27);
            }
            g.setFont(getFont());
            g.setColor(PhotofyTheme.TEXT);
            String caption = BasicGraphicsUtils.getClippedString(this, g.getFontMetrics(), title, width - 6);
            g.drawString(caption, 4, height + 22);
            g.dispose();
        }
    }
}
