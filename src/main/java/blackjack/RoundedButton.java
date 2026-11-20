package blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

@SuppressWarnings({"serial", "this-escape"})
public class RoundedButton extends JButton {

    private static final long serialVersionUID = 1L;

    public enum ButtonTheme {
        GOLD(new Color(212, 175, 55), new Color(180, 140, 35), new Color(240, 210, 100)),
        GREEN(new Color(34, 150, 75), new Color(24, 115, 55), new Color(50, 185, 95)),
        RED(new Color(195, 45, 45), new Color(155, 30, 30), new Color(225, 65, 65)),
        BLUE(new Color(40, 120, 200), new Color(28, 90, 160), new Color(65, 150, 235)),
        DARK(new Color(60, 65, 75), new Color(42, 46, 54), new Color(85, 92, 105));

        final Color base;
        final Color pressed;
        final Color hover;

        ButtonTheme(Color base, Color pressed, Color hover) {
            this.base = base;
            this.pressed = pressed;
            this.hover = hover;
        }
    }

    private ButtonTheme theme;
    private boolean isHovered;

    public RoundedButton(String text) {
        this(text, ButtonTheme.GOLD);
    }

    public RoundedButton(String text, ButtonTheme theme) {
        super(text);
        this.theme = theme != null ? theme : ButtonTheme.GOLD;

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setForeground(Color.WHITE);
        setFont(new Font("Arial", Font.BOLD, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(130, 42));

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

    public void setTheme(ButtonTheme theme) {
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
        int arc = 22;

        int yOffset = 0;
        if (getModel().isPressed()) {
            yOffset = 2;
        } else if (isHovered && isEnabled()) {
            yOffset = -1;
        }

        // Shadow
        if (isEnabled()) {
            g2.setColor(new Color(0, 0, 0, 60));
            g2.fillRoundRect(2, 4 + (yOffset > 0 ? 0 : 2), w - 4, h - 5, arc, arc);
        }

        // Background color
        Color bgColor;
        if (!isEnabled()) {
            bgColor = new Color(70, 75, 80, 160);
        } else if (getModel().isPressed()) {
            bgColor = theme.pressed;
        } else if (isHovered) {
            bgColor = theme.hover;
        } else {
            bgColor = theme.base;
        }

        // Button background with subtle gradient
        GradientPaint grad = new GradientPaint(0, yOffset, bgColor.brighter(), 0, h + yOffset, bgColor.darker());
        g2.setPaint(grad);
        g2.fillRoundRect(2, 2 + yOffset, w - 4, h - 5, arc, arc);

        // Border
        if (!isEnabled()) {
            g2.setColor(new Color(120, 125, 130, 120));
        } else if (isHovered) {
            g2.setColor(Color.WHITE);
        } else {
            g2.setColor(new Color(255, 255, 255, 180));
        }
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(2, 2 + yOffset, w - 5, h - 6, arc, arc);

        // Highlight sheen on top half
        if (isEnabled()) {
            g2.setColor(new Color(255, 255, 255, 45));
            g2.fillRoundRect(3, 3 + yOffset, w - 6, (h - 6) / 2, arc, arc);
        }

        // Text
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textX = (w - fm.stringWidth(getText())) / 2;
        int textY = ((h - fm.getHeight()) / 2) + fm.getAscent() + yOffset;

        if (!isEnabled()) {
            g2.setColor(new Color(170, 175, 180));
        } else {
            // Text shadow
            g2.setColor(new Color(0, 0, 0, 100));
            g2.drawString(getText(), textX + 1, textY + 1);
            g2.setColor(Color.WHITE);
        }
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }
}
