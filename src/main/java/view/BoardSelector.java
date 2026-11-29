package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** A rounded selector that keeps Swing's keyboard navigation and accessible combo-box model. */
final class BoardSelector<T> extends JComboBox<T> {
    private static final Color FILL = new Color(233, 232, 228);
    private static final Color HIGHLIGHT = new Color(242, 241, 238);

    BoardSelector() {
        setFont(PhotofyTheme.BUTTON);
        setForeground(PhotofyTheme.TEXT);
        setOpaque(false);
        setBorder(new EmptyBorder(0, 4, 0, 4));
        setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                     boolean selected, boolean focus) {
                putClientProperty("html.disable", true);
                super.getListCellRendererComponent(list, value, index, false, false);
                setOpaque(index >= 0);
                setBackground(selected ? FILL : Color.WHITE);
                setForeground(PhotofyTheme.TEXT);
                setBorder(new EmptyBorder(7, 11, 7, 10));
                setToolTipText(value == null ? null : value.toString());
                return this;
            }
        });
        setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override protected void paintComponent(Graphics graphics) {
                        Graphics2D g = (Graphics2D) graphics.create();
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g.translate(getWidth() / 2, getHeight() / 2);
                        g.setColor(isEnabled() ? PhotofyTheme.TEXT : Color.GRAY);
                        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g.drawPolyline(new int[]{-5, 0, 5}, new int[]{-2, 3, -2}, 3);
                        g.dispose();
                    }
                };
                arrow.setBorder(null);
                arrow.setOpaque(false);
                arrow.setContentAreaFilled(false);
                return arrow;
            }

            @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focus) {
                // The rounded field supplies the background, including while focused.
            }

            @Override public void paintCurrentValue(Graphics g, Rectangle bounds, boolean focus) {
                super.paintCurrentValue(g, bounds, false);
            }

            @Override protected ComboPopup createPopup() {
                BasicComboPopup popup = new BasicComboPopup(comboBox);
                popup.setBorder(BorderFactory.createLineBorder(new Color(214, 213, 209)));
                popup.getList().setBackground(Color.WHITE);
                return popup;
            }
        });
        addActionListener(e -> {
            Object board = getSelectedItem();
            setToolTipText(board == null ? null : board.toString());
        });
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(isEnabled() ? FILL : HIGHLIGHT);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
        if (isFocusOwner()) {
            g.setColor(PhotofyTheme.TEXT);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 15, 15);
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
