package view;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Image treatment shared by the board mosaic and pin picker. */
final class BoardArtwork {
    private BoardArtwork() { }

    static void fill(Graphics2D graphics, BufferedImage image, int x, int y, int width, int height) {
        if (image == null || width <= 0 || height <= 0) return;
        Graphics2D g = (Graphics2D) graphics.create(x, y, width, height);
        double scale = Math.max((double) width / image.getWidth(), (double) height / image.getHeight());
        int w = (int) Math.ceil(image.getWidth() * scale);
        int h = (int) Math.ceil(image.getHeight() * scale);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(image, (width - w) / 2, (height - h) / 2, w, h, null);
        g.dispose();
    }

    static void pencil(Graphics2D g, int x, int y) {
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y);
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setColor(Color.WHITE);
        p.fillRoundRect(0, 0, 30, 30, 12, 12);
        p.translate(6, 6);
        p.setColor(PhotofyTheme.TEXT);
        p.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        p.drawPolygon(new int[]{2, 3, 13, 16, 16, 6}, new int[]{16, 11, 1, 4, 5, 15}, 6);
        p.drawLine(10, 4, 14, 8);
        p.dispose();
    }
}
