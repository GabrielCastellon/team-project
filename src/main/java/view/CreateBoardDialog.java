package view;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;
import interface_adapter.boards.BoardsViewModel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class CreateBoardDialog {
    private CreateBoardDialog() { }

    static void show(JComponent parent, BoardsViewModel model, Consumer<String> submit) {
        long account = model.getAccountVersion();
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Create a board", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new BorderLayout(0, 20));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("Create a board", SwingConstants.CENTER);
        title.setFont(PhotofyTheme.HEADING);
        title.setForeground(PhotofyTheme.TEXT);
        form.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 24));
        body.setOpaque(false);
        body.add(emptyCover(), BorderLayout.CENTER);
        JTextField name = new JTextField(28) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (getText().isEmpty()) {
                    Graphics g = graphics.create();
                    g.setFont(getFont());
                    g.setColor(new Color(117, 116, 114));
                    g.drawString("Name your board", getInsets().left,
                            (getHeight() - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent());
                    g.dispose();
                }
            }
        };
        name.setOpaque(false);
        name.setFont(PhotofyTheme.FIELD.deriveFont(16f));
        name.setBorder(new EmptyBorder(4, 0, 2, 0));
        JPanel field = new JPanel(new BorderLayout()) {
            @Override protected void paintBorder(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(name.isFocusOwner() ? PhotofyTheme.TEXT : Color.LIGHT_GRAY);
                g.setStroke(new BasicStroke(name.isFocusOwner() ? 1.7f : 1f));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                g.dispose();
            }
        };
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(9, 14, 9, 14));
        JLabel label = new JLabel("Board name");
        label.setFont(PhotofyTheme.BODY.deriveFont(Font.BOLD, 12f));
        label.setLabelFor(name);
        field.add(label, BorderLayout.NORTH);
        field.add(name, BorderLayout.CENTER);
        name.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { field.repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { field.repaint(); }
        });
        JPanel input = new JPanel(new BorderLayout(0, 5));
        input.setOpaque(false);
        JLabel error = new JLabel(" ");
        error.setFont(PhotofyTheme.BODY);
        error.setForeground(PhotofyTheme.RED);
        input.add(field, BorderLayout.CENTER);
        input.add(error, BorderLayout.SOUTH);
        body.add(input, BorderLayout.SOUTH);
        form.add(body, BorderLayout.CENTER);

        JButton create = EditBoardDialog.pill("Create", true);
        create.setEnabled(false);
        name.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                error.setText(" ");
                create.setEnabled(!name.getText().isBlank());
            }
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });
        create.addActionListener(e -> {
            if (model.getAccountVersion() != account) {
                dialog.dispose();
                return;
            }
            name.setEditable(false);
            create.setEnabled(false);
            create.setText("Creating…");
            dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            model.onCreateCompleted(message -> {
                if (message.isEmpty() || model.getAccountVersion() != account) {
                    dialog.dispose();
                    return;
                }
                dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
                error.setText(message);
                create.setText("Create");
                name.setEditable(true);
                create.setEnabled(!name.getText().isBlank());
                name.requestFocusInWindow();
                name.selectAll();
            });
            submit.accept(name.getText().strip());
        });
        form.add(create, BorderLayout.SOUTH);
        dialog.setContentPane(form);
        dialog.getRootPane().setDefaultButton(create);
        dialog.getRootPane().registerKeyboardAction(e -> { if (name.isEditable()) dialog.dispose(); },
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent event) { name.requestFocusInWindow(); }
        });
        dialog.pack();
        dialog.setSize(Math.max(480, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(parent);
        JRootPane root = parent.getRootPane();
        JComponent dimmer = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 75));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        Component previous = root.getGlassPane();
        boolean wasVisible = previous.isVisible();
        root.setGlassPane(dimmer);
        dimmer.setVisible(true);
        try {
            dialog.setVisible(true);
        } finally {
            model.onCreateCompleted(null);
            root.setGlassPane(previous);
            previous.setVisible(wasVisible);
            dialog.dispose();
        }
    }

    private static JComponent emptyCover() {
        return new JPanel() {
            @Override public Dimension getPreferredSize() { return new Dimension(160, 110); }
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.translate((getWidth() - 156) / 2, (getHeight() - 104) / 2);
                g.setColor(new Color(231, 230, 226));
                g.fillRoundRect(0, 0, 156, 104, 18, 18);
                g.setColor(Color.WHITE);
                g.fillRect(103, 0, 2, 104);
                g.fillRect(105, 51, 51, 2);
                g.dispose();
            }
        };
    }
}
