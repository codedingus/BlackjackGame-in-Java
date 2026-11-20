package blackjack.tools;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * High-resolution vector-rendered Casino App Icon Generator.
 * Generates official macOS Big Sur+ squircle icons in all standard resolutions.
 */
public class GenerateIcon {

    public static void main(String[] args) throws Exception {
        int[] sizes = {16, 32, 64, 128, 256, 512, 1024};
        File iconsetDir = new File("target/BlackJack.iconset");
        if (!iconsetDir.exists() && !iconsetDir.mkdirs()) {
            System.err.println("Failed to create iconset directory: " + iconsetDir);
        }

        for (int size : sizes) {
            BufferedImage img = createIcon(size);
            if (size == 16) {
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_16x16.png"));
            } else if (size == 32) {
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_16x16@2x.png"));
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_32x32.png"));
            } else if (size == 64) {
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_32x32@2x.png"));
            } else if (size == 128) {
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_128x128.png"));
            } else if (size == 256) {
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_128x128@2x.png"));
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_256x256.png"));
            } else if (size == 512) {
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_256x256@2x.png"));
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_512x512.png"));
                File resDir = new File("src/main/resources");
                if (resDir.exists() || resDir.mkdirs()) {
                    ImageIO.write(img, "PNG", new File(resDir, "icon.png"));
                }
            } else if (size == 1024) {
                ImageIO.write(img, "PNG", new File(iconsetDir, "icon_512x512@2x.png"));
            }
        }
        System.out.println("Casino icon assets generated successfully.");
    }

    private static BufferedImage createIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double s = size / 1024.0;

        int pad = (int)(80 * s);
        int rectSize = (int)(864 * s);
        int cornerRadius = (int)(190 * s);

        RoundRectangle2D squircle = new RoundRectangle2D.Double(pad, pad, rectSize, rectSize, cornerRadius, cornerRadius);

        // Shadow under squircle
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fill(new RoundRectangle2D.Double(pad, pad + 15 * s, rectSize, rectSize, cornerRadius, cornerRadius));

        // Dark luxury gradient
        GradientPaint bgGrad = new GradientPaint(
            (float)(512 * s), (float)(pad), new Color(18, 48, 30),
            (float)(512 * s), (float)(pad + rectSize), new Color(7, 20, 13)
        );
        g2.setPaint(bgGrad);
        g2.fill(squircle);

        // Inner gold border
        g2.setColor(new Color(212, 175, 55, 180));
        g2.setStroke(new BasicStroke((float)(10 * s)));
        g2.draw(squircle);

        // Inner ring
        int ringPad = (int)(pad + 30 * s);
        int ringSize = (int)(rectSize - 60 * s);
        int ringRadius = (int)(cornerRadius - 20 * s);
        g2.setColor(new Color(212, 175, 55, 60));
        g2.setStroke(new BasicStroke((float)(3 * s)));
        g2.draw(new RoundRectangle2D.Double(ringPad, ringPad, ringSize, ringSize, ringRadius, ringRadius));

        // Two overlapping playing cards (A♠ and J♠)
        int cardW = (int)(260 * s);
        int cardH = (int)(380 * s);
        int cardCorner = (int)(22 * s);

        // Back card: J♠ (tilted left)
        Graphics2D gCard1 = (Graphics2D) g2.create();
        gCard1.translate(440 * s, 480 * s);
        gCard1.rotate(Math.toRadians(-12));
        drawCard(gCard1, -cardW / 2, -cardH / 2, cardW, cardH, cardCorner, "J", "♠", Color.BLACK, s);
        gCard1.dispose();

        // Front card: A♠ (tilted right)
        Graphics2D gCard2 = (Graphics2D) g2.create();
        gCard2.translate(560 * s, 500 * s);
        gCard2.rotate(Math.toRadians(12));
        drawCard(gCard2, -cardW / 2, -cardH / 2, cardW, cardH, cardCorner, "A", "♠", Color.BLACK, s);
        gCard2.dispose();

        // Casino Chip in the center/foreground
        int chipSize = (int)(220 * s);
        int chipX = (int)(512 * s - chipSize / 2);
        int chipY = (int)(680 * s - chipSize / 2);
        drawCasinoChip(g2, chipX, chipY, chipSize, s);

        // Title text: "BLACK JACK"
        g2.setColor(new Color(245, 230, 180));
        g2.setFont(new Font("Georgia", Font.BOLD, (int)(68 * s)));
        FontMetrics fm = g2.getFontMetrics();
        String title = "BLACK JACK";
        int textW = fm.stringWidth(title);
        g2.drawString(title, (int)(512 * s - textW / 2), (int)(pad + 110 * s));

        // Gold divider under title
        int lineW = (int)(280 * s);
        int lineY = (int)(pad + 130 * s);
        g2.setColor(new Color(212, 175, 55, 180));
        g2.setStroke(new BasicStroke((float)(4 * s)));
        g2.drawLine((int)(512 * s - lineW / 2), lineY, (int)(512 * s + lineW / 2), lineY);

        g2.dispose();
        return image;
    }

    private static void drawCard(Graphics2D g, int x, int y, int w, int h, int r, String rank, String suit, Color suitColor, double s) {
        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new RoundRectangle2D.Double(x + 8 * s, y + 8 * s, w, h, r, r));

        g.setColor(new Color(250, 248, 245));
        RoundRectangle2D body = new RoundRectangle2D.Double(x, y, w, h, r, r);
        g.fill(body);

        g.setColor(new Color(190, 180, 160));
        g.setStroke(new BasicStroke((float)(4 * s)));
        g.draw(body);

        g.setColor(suitColor);
        g.setFont(new Font("Arial", Font.BOLD, (int)(52 * s)));
        g.drawString(rank, (int)(x + 22 * s), (int)(y + 58 * s));

        g.setFont(new Font("Serif", Font.PLAIN, (int)(48 * s)));
        g.drawString(suit, (int)(x + 22 * s), (int)(y + 104 * s));

        g.setFont(new Font("Serif", Font.PLAIN, (int)(110 * s)));
        FontMetrics fm = g.getFontMetrics();
        int suitW = fm.stringWidth(suit);
        g.drawString(suit, x + (w - suitW) / 2, y + (h / 2) + (int)(38 * s));
    }

    private static void drawCasinoChip(Graphics2D g, int x, int y, int size, double s) {
        g.setColor(new Color(0, 0, 0, 100));
        g.fill(new Ellipse2D.Double(x + 6 * s, y + 10 * s, size, size));

        g.setColor(new Color(24, 24, 27));
        g.fill(new Ellipse2D.Double(x, y, size, size));

        g.setColor(new Color(212, 175, 55));
        g.setStroke(new BasicStroke((float)(8 * s)));
        g.draw(new Ellipse2D.Double(x + 4 * s, y + 4 * s, size - 8 * s, size - 8 * s));

        float[] dash = { (float)(14 * s), (float)(14 * s) };
        g.setStroke(new BasicStroke((float)(7 * s), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash, 0.0f));
        g.setColor(new Color(255, 255, 255, 200));
        g.draw(new Ellipse2D.Double(x + 20 * s, y + 20 * s, size - 40 * s, size - 40 * s));

        int inlayPad = (int)(42 * s);
        int inlaySize = size - inlayPad * 2;
        g.setColor(new Color(197, 160, 40));
        g.fill(new Ellipse2D.Double(x + inlayPad, y + inlayPad, inlaySize, inlaySize));

        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("Arial", Font.BOLD, (int)(48 * s)));
        FontMetrics fm = g.getFontMetrics();
        String text = "$100";
        int tw = fm.stringWidth(text);
        g.drawString(text, x + (size - tw) / 2, y + (size / 2) + (int)(16 * s));
    }
}

