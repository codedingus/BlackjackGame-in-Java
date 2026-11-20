package blackjack;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

@SuppressWarnings({"serial", "this-escape"})
public class AchievementsDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public AchievementsDialog(JFrame parent, Player player) {
        super(parent, "Achievements", ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setSize(560, 600);
        setLocationRelativeTo(parent);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(new Color(18, 22, 28));
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(212, 175, 55), 2),
                new EmptyBorder(22, 24, 22, 24)
        ));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, 6));
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("CASINO ACHIEVEMENTS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 22));
        titleLabel.setForeground(new Color(245, 215, 110));

        int unlockedCount = player != null ? player.getAchievementCount() : 0;
        int totalAchievements = Achievement.values().length;
        int pct = totalAchievements > 0 ? (unlockedCount * 100) / totalAchievements : 0;

        String subText = String.format("PLAYER: %s  •  %d / %d UNLOCKED (%d%%)",
                player != null ? player.getName() : "PLAYER",
                unlockedCount, totalAchievements, pct);

        JLabel subLabel = new JLabel(subText, SwingConstants.CENTER);
        subLabel.setFont(new Font("Arial", Font.BOLD, 12));
        subLabel.setForeground(new Color(200, 205, 215));

        // Custom Progress Bar
        JPanel progressPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(28, 33, 42));
                g2.fillRoundRect(0, 0, w, h, h, h);

                int fillW = Math.max(0, (int) (w * (pct / 100.0)));
                if (fillW > 0) {
                    GradientPaint gp = new GradientPaint(0, 0, new Color(245, 215, 100), fillW, 0, new Color(195, 145, 30));
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, fillW, h, h, h);
                }
                g2.setColor(new Color(212, 175, 55, 120));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
                g2.dispose();
            }
        };
        progressPanel.setOpaque(false);
        progressPanel.setPreferredSize(new Dimension(500, 10));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subLabel, BorderLayout.CENTER);
        headerPanel.add(progressPanel, BorderLayout.SOUTH);

        // List of Achievements
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        for (Achievement ach : Achievement.values()) {
            boolean unlocked = player != null && player.hasAchievement(ach);
            listPanel.add(createAchievementCard(ach, unlocked));
            listPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setOpaque(false);

        RoundedButton closeBtn = new RoundedButton("CLOSE", RoundedButton.ButtonTheme.DARK);
        closeBtn.setPreferredSize(new Dimension(140, 38));
        closeBtn.addActionListener(e -> dispose());
        footerPanel.add(closeBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE || e.getKeyCode() == KeyEvent.VK_ENTER) {
                    dispose();
                }
            }
        });
        setFocusable(true);
    }

    private JPanel createAchievementCard(Achievement ach, boolean unlocked) {
        JPanel card = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                if (unlocked) {
                    g2.setColor(new Color(24, 30, 40));
                    g2.fillRoundRect(0, 0, w, h, 12, 12);
                    g2.setColor(new Color(212, 175, 55, 180));
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
                } else {
                    g2.setColor(new Color(20, 24, 30, 180));
                    g2.fillRoundRect(0, 0, w, h, 12, 12);
                    g2.setColor(new Color(60, 68, 80, 120));
                    g2.setStroke(new BasicStroke(1.0f));
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
                }
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        card.setMaximumSize(new Dimension(500, 64));
        card.setPreferredSize(new Dimension(480, 60));

        // Left Icon Badge
        JLabel badgeLabel = new JLabel(unlocked ? "★" : "•", SwingConstants.CENTER);
        badgeLabel.setFont(new Font("SansSerif", Font.BOLD, unlocked ? 22 : 18));
        badgeLabel.setForeground(unlocked ? new Color(245, 215, 90) : new Color(85, 95, 110));
        badgeLabel.setPreferredSize(new Dimension(32, 32));

        // Center Info
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(ach.getTitle() + "  [" + ach.getTier() + "]");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        nameLabel.setForeground(unlocked ? Color.WHITE : new Color(130, 138, 150));

        JLabel descLabel = new JLabel(ach.getDescription());
        descLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        descLabel.setForeground(unlocked ? new Color(195, 200, 210) : new Color(85, 95, 110));

        textPanel.add(nameLabel);
        textPanel.add(descLabel);

        // Right Status
        JLabel statusLabel = new JLabel(unlocked ? "UNLOCKED" : "LOCKED", SwingConstants.RIGHT);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 10));
        statusLabel.setForeground(unlocked ? new Color(110, 235, 135) : new Color(95, 105, 120));
        statusLabel.setPreferredSize(new Dimension(75, 20));

        card.add(badgeLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.EAST);

        return card;
    }
}

