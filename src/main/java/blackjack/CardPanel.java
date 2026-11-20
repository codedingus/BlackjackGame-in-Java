package blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;

@SuppressWarnings({"serial", "this-escape"})
public class CardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient Card card;
    private final boolean hidden;

    private float flipProgress;
    private float slideProgress;
    private Timer flipTimer;
    private Timer slideTimer;

    private static final Color CARD_BG = new Color(253, 252, 250);
    private static final Color CARD_BORDER = new Color(200, 195, 185);
    private static final Color RED_SUIT = new Color(215, 25, 32);
    private static final Color BLACK_SUIT = new Color(26, 28, 32);

    private static final Color BACK_BG = new Color(130, 18, 28); // Royal Burgundy
    private static final Color BACK_BORDER = new Color(212, 175, 55); // Gold
    private static final Color BACK_PATTERN = new Color(90, 10, 18);

    public CardPanel(Card card, boolean hidden) {
        this.card = card;
        this.hidden = hidden;
        this.flipProgress = hidden ? 0.0f : 1.0f;
        this.slideProgress = 1.0f;

        setPreferredSize(new Dimension(106, 150));
        setMinimumSize(new Dimension(90, 130));
        setOpaque(false);
    }

    public Card getCard() {
        return card;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void animateSlideIn() {
        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }
        slideProgress = 0.0f;
        slideTimer = new Timer(15, null);
        final float step = 1.0f / 10.0f;
        slideTimer.addActionListener(e -> {
            slideProgress += step;
            if (slideProgress >= 1.0f) {
                slideProgress = 1.0f;
                slideTimer.stop();
            }
            repaint();
        });
        slideTimer.start();
    }

    public void animateFlip() {
        if (flipTimer != null && flipTimer.isRunning()) {
            flipTimer.stop();
        }
        flipProgress = 0.0f;
        flipTimer = new Timer(18, null);
        final float step = 1.0f / 16.0f;
        final boolean[] soundPlayed = { false };
        flipTimer.addActionListener(e -> {
            flipProgress += step;
            if (flipProgress >= 0.5f && !soundPlayed[0]) {
                soundPlayed[0] = true;
                SoundManager.getInstance().playCardFlip();
            }
            if (flipProgress >= 1.0f) {
                flipProgress = 1.0f;
                flipTimer.stop();
            }
            repaint();
        });
        flipTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        int cardW = w - 6;
        int cardH = h - 6;
        int x = 3;
        int y = 2;
        int arc = 16;

        // Apply slide animation translation
        if (slideProgress < 1.0f) {
            int slideOffset = (int) ((1.0f - slideProgress) * -22);
            g2.translate(0, slideOffset);
        }

        // Apply 3D flip horizontal scale
        if (flipProgress < 1.0f && flipProgress > 0.0f) {
            double scaleX = Math.abs(Math.cos(flipProgress * Math.PI));
            if (scaleX < 0.04) scaleX = 0.04;
            g2.translate(w / 2.0, 0);
            g2.scale(scaleX, 1.0);
            g2.translate(-w / 2.0, 0);
        }

        // Soft drop shadow
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillRoundRect(x + 2, y + 3, cardW, cardH, arc, arc);

        boolean showFace = (flipProgress >= 0.5f);
        if (showFace) {
            paintCardFace(g2, x, y, cardW, cardH, arc);
        } else {
            paintCardBack(g2, x, y, cardW, cardH, arc);
        }

        // Flip edge shadow reflection
        if (flipProgress > 0.0f && flipProgress < 1.0f) {
            float alpha = (float) Math.sin(flipProgress * Math.PI) * 0.3f;
            g2.setColor(new Color(0, 0, 0, Math.min(1.0f, Math.max(0.0f, alpha))));
            g2.fillRoundRect(x, y, cardW, cardH, arc, arc);
        }

        g2.dispose();
    }

    private void paintCardBack(Graphics2D g2, int x, int y, int w, int h, int arc) {
        // Base card
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, h, arc, arc);

        // Outer white border
        g2.setColor(CARD_BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w, h, arc, arc);

        // Inner burgundy felt pattern
        int margin = 5;
        int innerX = x + margin;
        int innerY = y + margin;
        int innerW = w - (margin * 2);
        int innerH = h - (margin * 2);

        Shape oldClip = g2.getClip();
        RoundRectangle2D innerClip = new RoundRectangle2D.Float(innerX, innerY, innerW, innerH, 10, 10);
        g2.clip(innerClip);

        g2.setColor(BACK_BG);
        g2.fillRect(innerX, innerY, innerW, innerH);

        // Lattice pattern
        g2.setColor(BACK_PATTERN);
        g2.setStroke(new BasicStroke(1f));
        int step = 8;
        for (int i = -innerH; i < innerW + innerH; i += step) {
            g2.drawLine(innerX + i, innerY, innerX + i + innerH, innerY + innerH);
            g2.drawLine(innerX + i, innerY + innerH, innerX + i + innerH, innerY);
        }

        // Inner gold pinstripe border
        g2.setClip(oldClip);
        g2.setColor(BACK_BORDER);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(innerX, innerY, innerW, innerH, 10, 10);

        // Center golden medallion
        int medSize = Math.min(innerW, innerH) / 2;
        int medX = innerX + (innerW - medSize) / 2;
        int medY = innerY + (innerH - medSize) / 2;

        g2.setColor(new Color(25, 5, 8));
        g2.fillOval(medX, medY, medSize, medSize);

        g2.setColor(BACK_BORDER);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(medX, medY, medSize, medSize);
        g2.drawOval(medX + 3, medY + 3, medSize - 6, medSize - 6);

        // Golden Ace/Casino emblem in medallion
        g2.setFont(new Font("Serif", Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        String emblem = "♠";
        int ex = medX + (medSize - fm.stringWidth(emblem)) / 2;
        int ey = medY + ((medSize - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(emblem, ex, ey);
    }

    private void paintCardFace(Graphics2D g2, int x, int y, int w, int h, int arc) {
        // Base card
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, h, arc, arc);

        // Outer border
        g2.setColor(CARD_BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w, h, arc, arc);

        if (card == null)
            return;

        boolean isRed = card.isRed();
        Color suitColor = isRed ? RED_SUIT : BLACK_SUIT;
        String suit = card.getSuitSymbol();
        String rank = card.getRankShort();

        // Corner indices (Top-Left)
        g2.setColor(suitColor);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString(rank, x + 8, y + 19);

        g2.setFont(new Font("Serif", Font.PLAIN, 14));
        g2.drawString(suit, x + 8, y + 34);

        // Corner indices (Bottom-Right, Inverted)
        AffineTransform originalTransform = g2.getTransform();
        g2.translate(x + w - 8, y + h - 8);
        g2.rotate(Math.PI);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString(rank, 0, 11);
        g2.setFont(new Font("Serif", Font.PLAIN, 14));
        g2.drawString(suit, 0, 26);
        g2.setTransform(originalTransform);

        // Center card art
        int innerPadX = 24;
        int innerPadY = 32;
        int cx = x + innerPadX;
        int cy = y + innerPadY;
        int cw = w - (innerPadX * 2);
        int ch = h - (innerPadY * 2);

        if (card.isAce()) {
            paintAceCenter(g2, cx, cy, cw, ch, suitColor, suit);
        } else if (card.isFaceCard()) {
            paintFaceCardCenter(g2, cx, cy, cw, ch, suitColor, card.getRank());
        } else {
            paintNumberPips(g2, cx, cy, cw, ch, suitColor, suit, card.getValue());
        }
    }

    private void paintAceCenter(Graphics2D g2, int x, int y, int w, int h, Color color, String suit) {
        g2.setColor(color);
        int fontSize = Math.min(w, h);
        g2.setFont(new Font("Serif", Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        int sx = x + (w - fm.stringWidth(suit)) / 2;
        int sy = y + ((h - fm.getHeight()) / 2) + fm.getAscent() - 2;
        g2.drawString(suit, sx, sy);

        // Gold subtle accent ring
        g2.setColor(new Color(212, 175, 55, 90));
        g2.setStroke(new BasicStroke(1.2f));
        int ringD = (int) (fontSize * 0.95);
        int rx = x + (w - ringD) / 2;
        int ry = y + (h - ringD) / 2;
        g2.drawOval(rx, ry, ringD, ringD);
    }

    private void paintFaceCardCenter(Graphics2D g2, int x, int y, int w, int h, Color suitColor, String rank) {
        // Decorative royal court frame
        g2.setColor(new Color(238, 230, 215));
        g2.fillRoundRect(x, y, w, h, 8, 8);

        g2.setColor(new Color(212, 175, 55));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(x, y, w, h, 8, 8);
        g2.drawRoundRect(x + 2, y + 2, w - 4, h - 4, 6, 6);

        // Center royal insignia
        String icon;
        String title;
        if ("King".equalsIgnoreCase(rank)) {
            icon = "K";
            title = "KING";
        } else if ("Queen".equalsIgnoreCase(rank)) {
            icon = "Q";
            title = "QUEEN";
        } else {
            icon = "J";
            title = "JACK";
        }

        g2.setColor(suitColor);
        g2.setFont(new Font("Georgia", Font.BOLD, (int) (w * 0.55)));
        FontMetrics fm = g2.getFontMetrics();
        int ix = x + (w - fm.stringWidth(icon)) / 2;
        int iy = y + (h / 2) + 6;
        g2.drawString(icon, ix, iy);

        // Title ribbon
        g2.setColor(new Color(212, 175, 55));
        g2.setFont(new Font("Arial", Font.BOLD, 10));
        FontMetrics fmTitle = g2.getFontMetrics();
        int tx = x + (w - fmTitle.stringWidth(title)) / 2;
        g2.drawString(title, tx, y + h - 6);
    }

    private void paintNumberPips(Graphics2D g2, int x, int y, int w, int h, Color color, String suit, int val) {
        g2.setColor(color);
        int pipFont = 20;
        g2.setFont(new Font("Serif", Font.PLAIN, pipFont));
        FontMetrics fm = g2.getFontMetrics();

        // Draw pip at fractional coords
        int pipW = fm.stringWidth(suit);
        int pipH = fm.getAscent() / 2;

        Runnable drawPipAt = () -> {
        };

        // Relative coordinates (0.0 to 1.0)
        double[][] positions;
        switch (val) {
            case 2:
                positions = new double[][] { { 0.5, 0.25 }, { 0.5, 0.75 } };
                break;
            case 3:
                positions = new double[][] { { 0.5, 0.2 }, { 0.5, 0.5 }, { 0.5, 0.8 } };
                break;
            case 4:
                positions = new double[][] { { 0.25, 0.25 }, { 0.75, 0.25 }, { 0.25, 0.75 }, { 0.75, 0.75 } };
                break;
            case 5:
                positions = new double[][] { { 0.25, 0.25 }, { 0.75, 0.25 }, { 0.5, 0.5 }, { 0.25, 0.75 },
                        { 0.75, 0.75 } };
                break;
            case 6:
                positions = new double[][] { { 0.25, 0.22 }, { 0.75, 0.22 }, { 0.25, 0.5 }, { 0.75, 0.5 },
                        { 0.25, 0.78 }, { 0.75, 0.78 } };
                break;
            case 7:
                positions = new double[][] { { 0.25, 0.2 }, { 0.75, 0.2 }, { 0.5, 0.35 }, { 0.25, 0.5 }, { 0.75, 0.5 },
                        { 0.25, 0.8 }, { 0.75, 0.8 } };
                break;
            case 8:
                positions = new double[][] { { 0.25, 0.2 }, { 0.75, 0.2 }, { 0.5, 0.35 }, { 0.25, 0.5 }, { 0.75, 0.5 },
                        { 0.5, 0.65 }, { 0.25, 0.8 }, { 0.75, 0.8 } };
                break;
            case 9:
                positions = new double[][] { { 0.25, 0.18 }, { 0.75, 0.18 }, { 0.25, 0.4 }, { 0.75, 0.4 }, { 0.5, 0.5 },
                        { 0.25, 0.62 }, { 0.75, 0.62 }, { 0.25, 0.82 }, { 0.75, 0.82 } };
                break;
            case 10:
                positions = new double[][] { { 0.25, 0.16 }, { 0.75, 0.16 }, { 0.5, 0.3 }, { 0.25, 0.42 },
                        { 0.75, 0.42 }, { 0.25, 0.62 }, { 0.75, 0.62 }, { 0.5, 0.74 }, { 0.25, 0.86 }, { 0.75, 0.86 } };
                break;
            default:
                positions = new double[][] { { 0.5, 0.5 } };
                break;
        }

        for (double[] pos : positions) {
            int px = (int) (x + pos[0] * w) - (pipW / 2);
            int py = (int) (y + pos[1] * h) + pipH;
            g2.drawString(suit, px, py);
        }
    }
}
