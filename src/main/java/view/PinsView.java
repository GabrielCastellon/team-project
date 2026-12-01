package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import interface_adapter.view_pins.ViewPinsPresenter;
import interface_adapter.view_pins.ViewPinsPresenter.PinCard;
import interface_adapter.discovery.DiscoveryPresenter.ThumbnailLoader;
import java.util.HashSet;
import java.util.Set;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Displays pin cards with photo descriptions, photographer credit, and thumbnails.
 * PinsView shows cards immediately and loads their thumbnails in the background.
 * End of Part 3 in sequence UML marks the selected photo saved.
 * Opening pins - PinsView.showPins(...) puts their descriptions on screen.
 * Owner lookup - findByOwnerId(ownerId) matches pin to owner.
 * Swing receives the pin description and determines how to display them in {@code List<PinCard>}.
 * Separate responsibility from JSON storage or login. Inherits from JPanel
 */
public class PinsView extends JPanel implements ViewPinsPresenter.View {
    //field for visible rows
    private final DefaultListModel<PinCard> pins = new DefaultListModel<>();
    private final DefaultListModel<PinCard> visiblePins = new DefaultListModel<>();
    private final boolean boardGallery;
    private int hoveredPin = -1;
    private final JLabel status = new JLabel();
    private final ThumbnailLoader thumbnailLoader;
    //maps icon to photo URL
    private Map<String, ImageIcon> thumbnails = new HashMap<>();
    private final SwingTaskRunner<ImageIcon> thumbnailTasks = new SwingTaskRunner<>();
    //checks if photo url is already downloading
    private final Set<String> loadingUrls = new HashSet<>();

    //Swing view for card for each pin
    public PinsView(ThumbnailLoader thumbnailLoader){
        this(thumbnailLoader, false);
    }

    PinsView(ThumbnailLoader thumbnailLoader, boolean boardGallery) {
        this(thumbnailLoader, boardGallery, null);
    }

    PinsView(ThumbnailLoader thumbnailLoader, boolean boardGallery, Consumer<PinCard> editPin) {
        super(new BorderLayout());
        this.thumbnailLoader = thumbnailLoader;
        this.boardGallery = boardGallery;
        //add takes composition and position
        JList<PinCard> list = new JList<>(boardGallery ? visiblePins : pins);
        JPanel card = new JPanel(new BorderLayout(0,6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10,10,10,10)
        ));

        JLabel thumbnail = new JLabel("Photo preview", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (Boolean.TRUE.equals(getClientProperty("showPencil"))) {
                    Graphics2D g = (Graphics2D) graphics.create();
                    g.setColor(new Color(0, 0, 0, 35));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                    BoardArtwork.pencil(g, getWidth() - 38, getHeight() - 38);
                    g.dispose();
                }
            }
        };
        thumbnail.setPreferredSize(new Dimension(240, 140));
        JLabel caption = new JLabel();
        JLabel credit = new JLabel();

        card.add(thumbnail, BorderLayout.NORTH);
        card.add(caption, BorderLayout.CENTER);
        card.add(credit, BorderLayout.SOUTH);

        if (boardGallery) {
            list.setLayoutOrientation(JList.HORIZONTAL_WRAP);
            list.setVisibleRowCount(-1);
            list.setFixedCellWidth(202);
            list.setFixedCellHeight(224);
            list.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createEmptyBorder(4, 0, 12, 14));
            thumbnail.setPreferredSize(new Dimension(188, 158));
            caption.setFont(PhotofyTheme.BUTTON);
            credit.setFont(PhotofyTheme.BODY);
        }
        caption.putClientProperty("html.disable", true);
        credit.putClientProperty("html.disable", true);

        list.setCellRenderer((rows, item, index, isSelected, hasFocus) -> {
            thumbnail.putClientProperty("showPencil", editPin != null && (index == hoveredPin || (hoveredPin < 0 && hasFocus)));
            String url = item.imageURL();
            ImageIcon icon = thumbnails.get(url);
            thumbnail.setIcon(icon); //Swing reuses this label for every row

            if(icon != null) {
                thumbnail.setText("");
            } else if (thumbnails.containsKey(url)) {
                thumbnail.setText("Preview unavailable");
            } else {
                thumbnail.setText("Loading photo...");
            }
            caption.setText(item.description());
            credit.setText("Photo by "+ item.photographer());

            Color background = rows.getBackground();
            Color foreground = rows.getForeground();
            if(isSelected && !boardGallery) {
                background = rows.getSelectionBackground();
                foreground = rows.getSelectionForeground();
            }
            card.setBackground(background);
            thumbnail.setForeground(foreground);
            caption.setForeground(foreground);
            credit.setForeground(foreground);
            return card;
        });
        if (boardGallery && editPin != null) installPinEditing(list, editPin);
        JScrollPane scroll = new JScrollPane(list);
        if (boardGallery) {
            scroll.setBorder(null);
            scroll.getViewport().setBackground(Color.WHITE);
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(24);
        }
        add(scroll, BorderLayout.CENTER);
        if (!boardGallery) add(status, BorderLayout.SOUTH);
    }

    private void installPinEditing(JList<PinCard> list, Consumer<PinCard> editPin) {
        list.getAccessibleContext().setAccessibleDescription("Use the arrow keys to select a pin. Press Enter to edit it.");
        MouseAdapter mouse = new MouseAdapter() {
            private void track(MouseEvent event) {
                Point point = event.getPoint();
                int index = list.locationToIndex(point);
                Rectangle cell = index < 0 ? null : list.getCellBounds(index, index);
                int next = cell != null && cell.contains(point) ? index : -1;
                if (hoveredPin != next) {
                    hoveredPin = next;
                    list.repaint();
                }
                boolean onPencil = next >= 0 && pencilBounds(cell).contains(point);
                list.setCursor(Cursor.getPredefinedCursor(onPencil ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
            @Override public void mouseMoved(MouseEvent event) { track(event); }
            @Override public void mouseEntered(MouseEvent event) { track(event); }
            @Override public void mouseExited(MouseEvent event) {
                hoveredPin = -1;
                list.repaint();
            }
            @Override public void mouseClicked(MouseEvent event) {
                int index = list.locationToIndex(event.getPoint());
                if (SwingUtilities.isLeftMouseButton(event) && index >= 0
                        && pencilBounds(list.getCellBounds(index, index)).contains(event.getPoint())) {
                    editPin.accept(list.getModel().getElementAt(index));
                }
            }
        };
        list.addMouseListener(mouse);
        list.addMouseMotionListener(mouse);
        list.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "editBoardPin");
        list.getActionMap().put("editBoardPin", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) {
                if (list.getSelectedValue() != null) editPin.accept(list.getSelectedValue());
            }
        });
    }

    private static Rectangle pencilBounds(Rectangle cell) {
        return new Rectangle(cell.x + 188 - 38, cell.y + 4 + 158 - 38, 30, 30);
    }

    int filterPins(String text) {
        String query = text.strip().toLowerCase(Locale.ROOT);
        hoveredPin = -1;
        visiblePins.clear();
        for (int i = 0; i < pins.size(); i++) {
            PinCard pin = pins.get(i);
            String searchable = pin.description() + " " + pin.photographer();
            if (searchable.toLowerCase(Locale.ROOT).contains(query)) visiblePins.addElement(pin);
        }
        return visiblePins.size();
    }

    private ImageIcon loadThumbnail(String imageURL) throws Exception {
        BufferedImage photo = thumbnailLoader.load(imageURL);
        if (boardGallery) {
            int width = 188;
            int height = 158;
            BufferedImage cropped = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = cropped.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.fillRoundRect(0, 0, width, height, 22, 22);
            g.setComposite(AlphaComposite.SrcIn);
            BoardArtwork.fill(g, photo, 0, 0, width, height);
            g.dispose();
            return new ImageIcon(cropped);
        }

        //scales real image into size of thumbnail
        double scale = Math.min(240.0/photo.getWidth(), 140.0/photo.getHeight());
        int width = Math.max(1, (int) (photo.getWidth()*scale));
        int height = Math.max(1, (int) (photo.getHeight()*scale));

        Image preview = photo.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(preview);
    }
    @Override
    /*handles case (1) lookup found pin and description, and (2) success but no pins saved yet
    Presenter now owns conversion from use-case output to display data. PinsView depends on the
    presenter's PinCard, fixing dependency.
     */
    public void showPins(List<PinCard> items) {
        Map<String, ImageIcon> currentThumbnails = new HashMap<>();
        thumbnails = currentThumbnails;

        pins.clear();
        pins.addAll(items);


        for (PinCard item: items){
            String url = item.imageURL();
            //skip a download that is already running; handles duplicate download
            if(loadingUrls.contains(url)){
                continue;
            }
            loadingUrls.add(url); //records loading photo
            thumbnailTasks.run(
                    () -> loadThumbnail(url), //SwingTaskRunner downloads and scales photo
                    (icon, error) -> {
                        loadingUrls.remove(url); //removes url once attempt is finished
                        //checks if card currently on screen still needs this url
                        for (int row = 0; row<pins.size(); row++){
                            PinCard card = pins.getElementAt(row);
                            if(url.equals(card.imageURL())){
                                thumbnails.put(url,icon);//maps url to icon when job finished
                                //asks Swing to draw the card again rendering the thumbnail
                                repaint();
                                break;
                            }
                        }

                    }
            );
        }
        if (items.isEmpty()) {
            status.setText("No saved pins yet");
        } else {
            status.setText("");
        }
    }

    @Override
    //handles case where lookup fails
    public void showError(String message){
        pins.clear();
        status.setText(message);
    }
}
