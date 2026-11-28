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
        int arc = 14;

        int yOffset = 0;
        if (getModel().isPressed()) {
            yOffset = 1;
        } else if (isHovered && isEnabled()) {
            yOffset = -1;
        }

        // Ambient depth shadow
        if (isEnabled()) {
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillRoundRect(2, 4 + yOffset, w - 4, h - 5, arc, arc);
            g2.setColor(new Color(0, 0, 0, 35));
            g2.fillRoundRect(1, 3 + yOffset, w - 2, h - 4, arc, arc);
        }

        // Background color
        Color bgColor;
        if (!isEnabled()) {
            bgColor = new Color(50, 54, 60, 180);
        } else if (getModel().isPressed()) {
            bgColor = theme.pressed;
        } else if (isHovered) {
            bgColor = theme.hover;
        } else {
            bgColor = theme.base;
        }

        // Rich vertical bevel gradient
        Color topGrad = new Color(
            Math.min(255, bgColor.getRed() + 25),
            Math.min(255, bgColor.getGreen() + 25),
            Math.min(255, bgColor.getBlue() + 25)
        );
        Color botGrad = new Color(
            Math.max(0, bgColor.getRed() - 25),
            Math.max(0, bgColor.getGreen() - 25),
            Math.max(0, bgColor.getBlue() - 25)
        );
        GradientPaint grad = new GradientPaint(0, 1 + yOffset, topGrad, 0, h - 2 + yOffset, botGrad);
        g2.setPaint(grad);
        g2.fillRoundRect(2, 2 + yOffset, w - 4, h - 5, arc, arc);

        // Top inner rim highlight (modern glass/metal bevel)
        if (isEnabled()) {
            g2.setColor(new Color(255, 255, 255, isHovered ? 65 : 40));
            g2.drawRoundRect(3, 3 + yOffset, w - 6, (h - 6) / 2, arc - 2, arc - 2);
        }

        // Border: Luminous and themed instead of harsh flat white
        if (!isEnabled()) {
            g2.setColor(new Color(90, 95, 105, 100));
            g2.setStroke(new BasicStroke(1.0f));
        } else if (isHovered) {
            g2.setColor(new Color(255, 255, 255, 240));
            g2.setStroke(new BasicStroke(1.5f));
        } else {
            g2.setColor(new Color(255, 255, 255, 120));
            g2.setStroke(new BasicStroke(1.1f));
        }
        g2.drawRoundRect(2, 2 + yOffset, w - 5, h - 6, arc, arc);

        // Text
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textX = (w - fm.stringWidth(getText())) / 2;
        int textY = ((h - fm.getHeight()) / 2) + fm.getAscent() + yOffset;

        if (!isEnabled()) {
            g2.setColor(new Color(130, 135, 142));
        } else {
            // Drop shadow
            g2.setColor(new Color(0, 0, 0, 160));
            g2.drawString(getText(), textX + 1, textY + 1);
            g2.setColor(Color.WHITE);
        }
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }
}
