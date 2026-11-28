package blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern luxury pill-shaped header button for the Casino top bar.
 * Replaces outdated wireframe rectangles with sleek capsule aesthetics,
 * subtle glassmorphism, and responsive glow states.
 */
@SuppressWarnings({"serial", "this-escape"})
public class HeaderButton extends JButton {

    private static final long serialVersionUID = 1L;

    public enum HeaderTheme {
        GOLD(new Color(212, 175, 55), new Color(34, 28, 16, 230), new Color(54, 44, 24, 240)),
        RED(new Color(225, 75, 75), new Color(42, 18, 20, 230), new Color(64, 24, 28, 240)),
        GREEN(new Color(52, 199, 89), new Color(16, 36, 24, 230), new Color(26, 56, 36, 240)),
        BLUE(new Color(70, 155, 245), new Color(16, 28, 46, 230), new Color(26, 44, 72, 240)),
        PURPLE(new Color(180, 125, 245), new Color(32, 20, 46, 230), new Color(48, 30, 68, 240)),
        DARK(new Color(175, 185, 200), new Color(24, 28, 36, 230), new Color(38, 44, 56, 240));

        final Color accent;
        final Color bgNormal;
        final Color bgHover;

        HeaderTheme(Color accent, Color bgNormal, Color bgHover) {
            this.accent = accent;
            this.bgNormal = bgNormal;
            this.bgHover = bgHover;
        }
    }

    private HeaderTheme theme;
    private boolean isHovered;

    public HeaderButton(String text) {
        this(text, HeaderTheme.DARK);
    }

    public HeaderButton(String text, HeaderTheme theme) {
        super(text);
        this.theme = theme != null ? theme : HeaderTheme.DARK;

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setForeground(new Color(235, 240, 248));
        setFont(new Font("Arial", Font.BOLD, 11));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(5, 12, 5, 12));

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

    public void setTheme(HeaderTheme theme) {
        this.theme = theme;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = 14;

        int yOffset = 0;
        if (getModel().isPressed()) {
            yOffset = 1;
        } else if (isHovered && isEnabled()) {
            yOffset = -1;
        }

        // Soft drop shadow
        if (isEnabled()) {
            g2.setColor(new Color(0, 0, 0, 75));
            g2.fill(new RoundRectangle2D.Double(1, 3 + yOffset, w - 2, h - 4, arc, arc));
        }

        // Pill background
        Color topBg;
        Color botBg;
        if (!isEnabled()) {
            topBg = new Color(30, 34, 40, 160);
            botBg = new Color(20, 24, 28, 160);
        } else if (getModel().isPressed()) {
            topBg = theme.bgNormal.darker();
            botBg = theme.bgNormal;
        } else if (isHovered) {
            topBg = theme.bgHover;
            botBg = theme.bgNormal;
        } else {
            topBg = theme.bgNormal;
            botBg = new Color(
                Math.max(0, theme.bgNormal.getRed() - 10),
                Math.max(0, theme.bgNormal.getGreen() - 10),
                Math.max(0, theme.bgNormal.getBlue() - 10),
                theme.bgNormal.getAlpha()
            );
        }

        GradientPaint bgGrad = new GradientPaint(0, 1 + yOffset, topBg, 0, h - 2 + yOffset, botBg);
        g2.setPaint(bgGrad);
        RoundRectangle2D pillShape = new RoundRectangle2D.Double(1, 1 + yOffset, w - 2, h - 3, arc, arc);
        g2.fill(pillShape);

        // Refined accent border (zero harsh 1px white wireframe)
        if (!isEnabled()) {
            g2.setColor(new Color(80, 85, 95, 100));
            g2.setStroke(new BasicStroke(1.0f));
        } else if (isHovered) {
            // Luminous glowing border on hover
            g2.setColor(theme.accent);
            g2.setStroke(new BasicStroke(1.4f));
        } else {
            // Subtle luxury metallic border
            Color ac = theme.accent;
            g2.setColor(new Color(ac.getRed(), ac.getGreen(), ac.getBlue(), 125));
            g2.setStroke(new BasicStroke(1.1f));
        }
        g2.draw(new RoundRectangle2D.Double(1.5, 1.5 + yOffset, w - 3, h - 4, arc, arc));

        // Subtle top glass sheen
        if (isEnabled()) {
            g2.setColor(new Color(255, 255, 255, isHovered ? 35 : 20));
            g2.draw(new RoundRectangle2D.Double(2.5, 2.5 + yOffset, w - 5, (h - 5) / 2.0, arc - 2, arc - 2));
        }

        // Button Text
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textX = (w - fm.stringWidth(getText())) / 2;
        int textY = ((h - fm.getHeight()) / 2) + fm.getAscent() + yOffset;

        if (!isEnabled()) {
            g2.setColor(new Color(130, 135, 145));
        } else {
            // Drop shadow behind text
            g2.setColor(new Color(0, 0, 0, 180));
            g2.drawString(getText(), textX + 1, textY + 1);

            if (isHovered) {
                g2.setColor(Color.WHITE);
            } else {
                g2.setColor(new Color(230, 235, 245));
            }
        }
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }
}
