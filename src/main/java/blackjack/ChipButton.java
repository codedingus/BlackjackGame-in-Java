package blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

@SuppressWarnings({"serial", "this-escape"})
public class ChipButton extends JButton {

    private static final long serialVersionUID = 1L;

    private final Color chipColor;
    private final Color stripeColor;
    private final int amount;
    private boolean isHovered;
    private boolean isSelectedChip;

    public ChipButton(String text, Color chipColor) {
        super(text);
        int parsed = 0;
        try {
            parsed = Integer.parseInt(text.replaceAll("[^0-9]", ""));
        } catch (Exception ignored) {}
        this.amount = parsed;
        this.chipColor = chipColor != null ? chipColor : getPresetColor(parsed);
        this.stripeColor = getPresetStripe(parsed);
        initButton();
    }

    public ChipButton(int amount, Color chipColor, Color stripeColor) {
        super(String.valueOf(amount));
        this.amount = amount;
        this.chipColor = chipColor != null ? chipColor : getPresetColor(amount);
        this.stripeColor = stripeColor != null ? stripeColor : getPresetStripe(amount);
        initButton();
    }

    public ChipButton(int amount, Color chipColor, Color stripeColor, Color accentColor) {
        this(amount, chipColor, stripeColor);
    }

    public ChipButton(int amount) {
        this(amount, getPresetColor(amount), getPresetStripe(amount));
    }

    private void initButton() {
        setPreferredSize(new Dimension(72, 72));
        setMinimumSize(new Dimension(64, 64));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    isHovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
        });
    }

    public int getAmount() {
        return amount;
    }

    public void setSelectedChip(boolean selected) {
        if (this.isSelectedChip != selected) {
            this.isSelectedChip = selected;
            repaint();
        }
    }

    public boolean isSelectedChip() {
        return isSelectedChip;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h) - 8;
        int x = (w - size) / 2;
        int y = (h - size) / 2;

        if (getModel().isPressed()) {
            y += 2;
        } else if (isHovered && isEnabled()) {
            y -= 2;
        } else if (isSelectedChip && isEnabled()) {
            y -= 2;
        }

        // 1. Soft clean drop shadow
        g2.setColor(new Color(0, 0, 0, 75));
        g2.fillOval(x + 1, y + 4, size - 2, size - 2);

        // 2. Active Selection or Hover Halo
        if (isSelectedChip && isEnabled()) {
            g2.setColor(new Color(255, 215, 0, 200));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(x - 2, y - 2, size + 4, size + 4);
        } else if (isHovered && isEnabled()) {
            g2.setColor(new Color(255, 255, 255, 75));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(x - 1, y - 1, size + 2, size + 2);
        }

        // 3. Clean 3D Clay Base Disc
        Color cLight = blend(chipColor, Color.WHITE, 0.14f);
        Color cDark = blend(chipColor, Color.BLACK, 0.22f);
        GradientPaint bodyPaint = new GradientPaint(x, y, cLight, x + size, y + size, cDark);
        g2.setPaint(bodyPaint);
        g2.fillOval(x, y, size, size);

        // Outer fine rim
        g2.setColor(new Color(0, 0, 0, 65));
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawOval(x, y, size, size);

        // 4. Six Clean, Bold Edge Stripes
        double cx = x + (size / 2.0);
        double cy = y + (size / 2.0);
        double rOuter = size / 2.0;
        double rInner = size * 0.32;

        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(i * 60.0);
            drawCleanTab(g2, cx, cy, rInner, rOuter, angle - 0.10, angle + 0.10, stripeColor);
        }

        // 5. Clean Central Inlay with Gold Border
        int inlayD = (int) (size * 0.62);
        int inX = (int) (cx - inlayD / 2.0);
        int inY = (int) (cy - inlayD / 2.0);

        Color inlayColor = getInlayColor(amount, chipColor);
        Color inLight = blend(inlayColor, Color.WHITE, 0.10f);
        Color inDark = blend(inlayColor, Color.BLACK, 0.20f);
        g2.setPaint(new GradientPaint(inX, inY, inLight, inX + inlayD, inY + inlayD, inDark));
        g2.fillOval(inX, inY, inlayD, inlayD);

        // Gold Ring
        g2.setColor(new Color(212, 175, 55));
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawOval(inX, inY, inlayD, inlayD);

        // 6. Clean, Bold Denomination Text
        String valText = "$" + (amount > 0 ? amount : getText());
        int fontSize = (int) (size * (valText.length() >= 4 ? 0.26 : 0.30));
        g2.setFont(new Font("Arial", Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (int) (cx - (fm.stringWidth(valText) / 2.0));
        int ty = (int) (cy + ((fm.getAscent() - fm.getDescent()) / 2.0));

        // Crisp text shadow for definition
        g2.setColor(new Color(0, 0, 0, 160));
        g2.drawString(valText, tx + 1, ty + 1);

        Color textColor = getTextColor(amount);
        g2.setColor(textColor);
        g2.drawString(valText, tx, ty);

        // 7. Subtle Specular Sheen (Top Half)
        if (isEnabled()) {
            GradientPaint sheen = new GradientPaint(
                    x, y, new Color(255, 255, 255, 70),
                    x, y + (size / 2), new Color(255, 255, 255, 0)
            );
            g2.setPaint(sheen);
            g2.fillOval(x + 2, y + 2, size - 4, size / 2);
        }

        // 8. Disabled State
        if (!isEnabled()) {
            g2.setColor(new Color(15, 20, 26, 160));
            g2.fillOval(x, y, size, size);
        }

        g2.dispose();
    }

    private void drawCleanTab(Graphics2D g2, double cx, double cy, double rIn, double rOut,
                              double startAngle, double endAngle, Color color) {
        Path2D.Double path = new Path2D.Double();
        int steps = 4;
        for (int i = 0; i <= steps; i++) {
            double a = startAngle + (endAngle - startAngle) * (i / (double) steps);
            double px = cx + rOut * Math.cos(a);
            double py = cy + rOut * Math.sin(a);
            if (i == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        for (int i = steps; i >= 0; i--) {
            double a = startAngle + (endAngle - startAngle) * (i / (double) steps);
            double px = cx + rIn * Math.cos(a);
            double py = cy + rIn * Math.sin(a);
            path.lineTo(px, py);
        }
        path.closePath();
        g2.setColor(color);
        g2.fill(path);
    }

    private static Color getPresetColor(int amount) {
        return switch (amount) {
            case 10 -> new Color(30, 100, 210);   // Royal Blue
            case 25 -> new Color(24, 135, 70);    // Casino Green
            case 50 -> new Color(215, 38, 45);    // Casino Red
            case 100 -> new Color(28, 30, 36);    // Onyx Black
            case 500 -> new Color(125, 40, 165);  // Imperial Purple
            default -> new Color(35, 40, 50);
        };
    }

    private static Color getPresetStripe(int amount) {
        return switch (amount) {
            case 100 -> new Color(212, 175, 55);  // Gold stripes on black
            case 500 -> new Color(245, 175, 45);  // Gold stripes on purple
            default -> Color.WHITE;
        };
    }

    private static Color getInlayColor(int amount, Color base) {
        return switch (amount) {
            case 10 -> new Color(16, 45, 95);
            case 25 -> new Color(12, 60, 32);
            case 50 -> new Color(95, 16, 20);
            case 100 -> new Color(14, 15, 18);
            case 500 -> new Color(55, 15, 75);
            default -> blend(base, Color.BLACK, 0.45f);
        };
    }

    private static Color getTextColor(int amount) {
        return switch (amount) {
            case 100 -> new Color(255, 215, 75);  // Gold
            case 500 -> new Color(255, 225, 115); // Light Gold
            default -> Color.WHITE;
        };
    }

    private static Color blend(Color c1, Color c2, float ratio) {
        float iRatio = 1.0f - ratio;
        int r = Math.min(255, Math.max(0, (int) (c1.getRed() * iRatio + c2.getRed() * ratio)));
        int g = Math.min(255, Math.max(0, (int) (c1.getGreen() * iRatio + c2.getGreen() * ratio)));
        int b = Math.min(255, Math.max(0, (int) (c1.getBlue() * iRatio + c2.getBlue() * ratio)));
        return new Color(r, g, b, c1.getAlpha());
    }
}
