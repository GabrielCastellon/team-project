package view;

import interface_adapter.discovery.DiscoveryPresenter.ThumbnailLoader;
import interface_adapter.edit_boards.EditBoardEditorState;
import interface_adapter.edit_boards.EditBoardEditorState.PinChoice;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class EditBoardDialog {
    private String name;
    private boolean deleteRequested;
    private String destinationBoardId;
    private final String initialError;
    private final Map<String, String> boardNames;

    EditBoardDialog() { this("", Map.of()); }

    EditBoardDialog(String initialError, Map<String, String> boardNames) {
        this.initialError = initialError;
        this.boardNames = boardNames;
    }

    private JLabel errorLabel() {
        JLabel error = new JLabel(initialError);
        error.setForeground(PhotofyTheme.RED);
        error.setFont(PhotofyTheme.BODY);
        error.setVisible(!initialError.isEmpty());
        return error;
    }

    private record BoardChoice(String id, String name) {
        @Override public String toString() { return name; }
    }

    public boolean isDeleteRequested() {
        return deleteRequested;
    }

    private static JPanel confirmationPanel(String heading, String boardName, String explanation,
                                            JButton cancel, JButton confirm) {
        JPanel confirmation = new JPanel(new BorderLayout(0, 14));
        confirmation.setBackground(Color.WHITE);
        confirmation.setBorder(new EmptyBorder(24, 26, 22, 26));
        JLabel title = new JLabel(heading);
        title.setFont(PhotofyTheme.HEADING);
        title.setForeground(PhotofyTheme.TEXT);
        confirmation.add(title, BorderLayout.NORTH);

        JPanel details = new JPanel(new BorderLayout(0, 6));
        details.setOpaque(false);
        JLabel board = new JLabel("Board: " + boardName);
        board.putClientProperty("html.disable", Boolean.TRUE);
        board.setFont(PhotofyTheme.BUTTON);
        board.setToolTipText(boardName);
        // Give confirmations the same reading width as the board-name field in the editor.
        int textWidth = 388;
        board.setPreferredSize(new Dimension(textWidth, board.getPreferredSize().height));
        details.add(board, BorderLayout.NORTH);
        JTextArea message = new JTextArea(explanation);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.setFocusable(false);
        message.setOpaque(false);
        message.setForeground(PhotofyTheme.TEXT);
        message.setFont(PhotofyTheme.FIELD);
        // Measure wrapped lines at the prompt width before the dialog is packed.
        message.setSize(textWidth, Short.MAX_VALUE);
        message.setPreferredSize(new Dimension(textWidth, message.getPreferredSize().height));
        details.add(message, BorderLayout.CENTER);
        confirmation.add(details, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setBorder(new EmptyBorder(6, 0, 0, 0));
        actions.setOpaque(false);
        actions.add(Box.createHorizontalGlue());
        actions.add(cancel);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(confirm);
        confirmation.add(actions, BorderLayout.SOUTH);
        return confirmation;
    }
    private List<String> selectedPinIds = List.of();

    private static void installConfirmation(JDialog dialog, JPanel editor, JButton trigger,
                                            JButton save, JComponent returnFocus, String heading,
                                            String subject, String explanation, JButton confirm) {
        String editorTitle = dialog.getTitle();
        JButton cancel = pill("Cancel", false);
        JPanel confirmation = confirmationPanel(heading, subject, explanation, cancel, confirm);
        Rectangle editorBounds = new Rectangle();
        Dimension editorMinimum = new Dimension();
        dialog.setContentPane(editor);
        trigger.addActionListener(event -> {
            editorBounds.setBounds(dialog.getBounds());
            editorMinimum.setSize(dialog.getMinimumSize());
            dialog.setMinimumSize(null);
            dialog.setContentPane(confirmation);
            dialog.setTitle(trigger.getText());
            dialog.pack();
            dialog.setMinimumSize(dialog.getSize());
            dialog.setLocation(editorBounds.x + (editorBounds.width - dialog.getWidth()) / 2,
                    editorBounds.y + (editorBounds.height - dialog.getHeight()) / 2);
            dialog.getRootPane().setDefaultButton(cancel);
            cancel.requestFocusInWindow();
        });
        cancel.addActionListener(event -> {
            dialog.setContentPane(editor);
            dialog.setTitle(editorTitle);
            dialog.setMinimumSize(editorMinimum);
            dialog.setBounds(editorBounds);
            dialog.validate();
            dialog.getRootPane().setDefaultButton(save);
            returnFocus.requestFocusInWindow();
        });
        dialog.getRootPane().registerKeyboardAction(event -> {
            if (cancel.isShowing()) cancel.doClick(0);
            else dialog.dispose();
        }, KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    static JButton pill(String text, boolean primary) {
        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = isEnabled() ? getBackground() : new Color(235, 233, 230);
                if (isEnabled() && (getModel().isRollover() || getModel().isPressed())) {
                    fill = fill.darker();
                }
                g.setColor(fill);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setBackground(primary ? PhotofyTheme.RED : new Color(241, 239, 236));
        button.setForeground(primary ? Color.WHITE : PhotofyTheme.TEXT);
        button.setFont(PhotofyTheme.BUTTON);
        button.setBorder(new EmptyBorder(11, 19, 11, 19));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    boolean show(Component parent, EditBoardEditorState state, boolean addOnly,
                 List<String> originalPins, ThumbnailLoader thumbnails) {
        return show(parent, state, addOnly, originalPins, thumbnails, false);
    }

    boolean show(Component parent, EditBoardEditorState state, boolean addOnly,
                 List<String> originalPins, ThumbnailLoader thumbnails, boolean allowDelete) {
        deleteRequested = false;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent),
                addOnly ? "Add pins" : "Edit board", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 26, 24, 26));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(addOnly ? "Add pins" : "Edit board");
        title.setFont(PhotofyTheme.HEADING);
        title.setForeground(PhotofyTheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(12));
        JTextField nameField = new JTextField(state.name(), 26);
        nameField.setFont(PhotofyTheme.FIELD);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 203, 200)),
                new EmptyBorder(10, 12, 10, 12)));
        if (!addOnly) {
            JLabel label = new JLabel("Board name");
            label.setFont(PhotofyTheme.BUTTON);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            heading.add(label);
            heading.add(Box.createVerticalStrut(6));
            nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
            nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            heading.add(nameField);
        } else {
            JLabel subtitle = new JLabel("Add saved pins to " + state.name());
            subtitle.putClientProperty("html.disable", Boolean.TRUE);
            subtitle.setFont(PhotofyTheme.BODY);
            subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            heading.add(subtitle);
        }
        JLabel error = errorLabel();
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(error);
        panel.add(heading, BorderLayout.NORTH);

        BoardPinPicker picker = addOnly ? new BoardPinPicker(state.availablePins(), originalPins,
                state.selectedPinIds(), thumbnails) : null;
        if (picker != null) panel.add(picker, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton cancel = pill("Cancel", false);
        JButton save = pill(addOnly ? "Add selected pins" : "Save changes", true);
        if (picker != null) {
            picker.onSelectionChanged(() -> {
                int count = picker.selectedIds().size();
                save.setText(count == 0 ? "Add pins" : "Add " + count + (count == 1 ? " pin" : " pins"));
                save.setEnabled(count > 0);
            });
        }
        boolean[] confirmed = {false};
        cancel.addActionListener(event -> dialog.dispose());
        save.addActionListener(event -> {
            name = addOnly ? state.name() : nameField.getText();
            if (!addOnly) {
                String candidate = name.strip();
                boolean duplicate = boardNames.entrySet().stream().anyMatch(entry ->
                        !entry.getKey().equals(state.boardId()) && entry.getValue().equals(candidate));
                if (candidate.isEmpty() || duplicate) {
                    error.setText(duplicate ? "You already have a board with that name." : "Enter a board name.");
                    error.setVisible(true);
                    dialog.pack();
                    nameField.requestFocusInWindow();
                    nameField.selectAll();
                    return;
                }
            }
            List<String> selected = new ArrayList<>(originalPins);
            if (picker != null) selected.addAll(picker.selectedIds());
            selectedPinIds = List.copyOf(selected);
            confirmed[0] = true;
            dialog.dispose();
        });
        actions.add(cancel);
        actions.add(save);
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        dialog.setContentPane(panel);
        dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        if (!addOnly && allowDelete) {
            JButton delete = pill("Delete board", false);
            delete.setForeground(PhotofyTheme.RED);
            JButton confirmDelete = pill("Delete board", true);
            confirmDelete.addActionListener(event -> {
                deleteRequested = true;
                dialog.dispose();
            });
            installConfirmation(dialog, panel, delete, save, nameField, "Delete board?", state.name(),
                    "Deleting this board is permanent. Your pins will stay in Saved pins.", confirmDelete);
            footer.add(delete, BorderLayout.WEST);
        }
        footer.add(actions, BorderLayout.EAST);
        panel.add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(addOnly ? 570 : 420, Math.min(dialog.getHeight(), 300)));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return confirmed[0];
    }

    boolean editPin(Component parent, EditBoardEditorState state, PinChoice pin, Map<String, String> boards,
                    List<String> originalPins, ThumbnailLoader thumbnails) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Edit this pin",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(22, 18));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 24, 20, 24));
        JLabel header = new JLabel("Edit this pin", SwingConstants.CENTER);
        header.setFont(PhotofyTheme.HEADING);
        JPanel heading = new JPanel(new BorderLayout(0, 6));
        heading.setOpaque(false);
        heading.add(header, BorderLayout.NORTH);
        heading.add(errorLabel(), BorderLayout.SOUTH);
        panel.add(heading, BorderLayout.NORTH);
        JLabel preview = new JLabel() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
                g.setColor(new Color(233, 230, 227));
                g.fillRect(0, 0, getWidth(), getHeight());
                BoardArtwork.fill(g, (BufferedImage) getClientProperty("photo"), 0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        preview.setPreferredSize(new Dimension(156, 200));
        panel.add(preview, BorderLayout.EAST);
        JPanel info = new JPanel(new BorderLayout(0, 16));
        info.setOpaque(false);
        info.setPreferredSize(new Dimension(318, 208));
        JLabel board = new JLabel("Board");
        board.setFont(PhotofyTheme.BUTTON);
        JComboBox<BoardChoice> destinations = new BoardSelector<>();
        destinations.addItem(new BoardChoice(state.boardId(), state.name()));
        boards.entrySet().stream().filter(entry -> !entry.getKey().equals(state.boardId()))
                .sorted(Map.Entry.comparingByValue(String.CASE_INSENSITIVE_ORDER))
                .forEach(entry -> destinations.addItem(new BoardChoice(entry.getKey(), entry.getValue())));
        destinations.setPreferredSize(new Dimension(200, 42));
        destinations.setEnabled(destinations.getItemCount() > 1);
        board.setLabelFor(destinations);
        JPanel field = new JPanel(new BorderLayout(0, 6));
        field.setOpaque(false);
        field.add(board, BorderLayout.NORTH);
        field.add(destinations, BorderLayout.CENTER);
        info.add(field, BorderLayout.NORTH);
        JTextArea caption = new JTextArea(pin.description() == null ? "Untitled pin" : pin.description());
        caption.setFont(PhotofyTheme.BODY.deriveFont(15f));
        caption.setForeground(PhotofyTheme.TEXT);
        caption.setBorder(new EmptyBorder(1, 0, 3, 6));
        caption.getAccessibleContext().setAccessibleName("Pin description");
        caption.setLineWrap(true);
        caption.setWrapStyleWord(true);
        caption.setEditable(false);
        caption.setCaretPosition(0);
        JScrollPane description = new JScrollPane(caption, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        description.setBorder(null);
        description.getViewport().setBackground(Color.WHITE);
        info.add(description, BorderLayout.CENTER);
        panel.add(info, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton cancel = pill("Cancel", false);
        JButton remove = pill("Remove from board", false);
        JButton save = pill("Save", true);
        save.setEnabled(false);
        destinations.addActionListener(event -> save.setEnabled(destinations.getSelectedIndex() > 0));
        boolean[] confirmed = {false};
        cancel.addActionListener(event -> dialog.dispose());
        JButton confirmRemove = pill("Remove pin", true);
        confirmRemove.addActionListener(event -> {
            name = state.name();
            selectedPinIds = originalPins.stream().filter(id -> !id.equals(pin.pinId())).toList();
            confirmed[0] = true;
            dialog.dispose();
        });
        save.addActionListener(event -> {
            BoardChoice destination = (BoardChoice) destinations.getSelectedItem();
            if (destination != null && !state.boardId().equals(destination.id())) {
                destinationBoardId = destination.id();
                confirmed[0] = true;
                dialog.dispose();
            }
        });
        actions.add(cancel);
        actions.add(save);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(remove, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        panel.add(footer, BorderLayout.SOUTH);
        installConfirmation(dialog, panel, remove, save, remove, "Remove pin from this board?", state.name(),
                "Your pin stays in Saved pins and on your other boards.", confirmRemove);
        dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setMinimumSize(dialog.getSize());
        dialog.setLocationRelativeTo(parent);
        if (thumbnails != null) {
            new SwingTaskRunner<BufferedImage>().run(() -> thumbnails.load(pin.imageUrl()), (photo, failure) -> {
                preview.putClientProperty("photo", photo);
                preview.repaint();
            });
        }
        dialog.setVisible(true);
        return confirmed[0];
    }

    String getDestinationBoardId() { return destinationBoardId; }
    String getName() { return name; }
    List<String> getSelectedPinIds() { return selectedPinIds; }
}
