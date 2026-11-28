package blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@SuppressWarnings({ "serial", "this-escape" })
public class CasinoTablePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient GameManager gameManager;

    private final JPanel dealerCardsPanel;
    private final JPanel playerCardsPanel;

    private final JLabel dealerScoreLabel;
    private final JLabel playerScoreLabel;

    private TableTheme theme = TableTheme.EMERALD;

    private String outcomeBannerText = "";
    private Color outcomeBannerColor = Color.WHITE;
    private boolean showOutcomeBanner = false;

    private String dealerCommentary = "Welcome to Black Jack. Place your bet to begin.";
    private String advisorHint = null;
    private boolean showCardCount = false;

    private int selectedChipAmount = 50;
    private boolean isHoveringBettingSpot = false;
    private transient Consumer<Boolean> onBettingSpotClicked;

    public CasinoTablePanel(GameManager gameManager) {
        this.gameManager = gameManager;

        setLayout(new BorderLayout());
        setOpaque(true);

        // Center felt area holding dealer, felt text, player, and betting circle
        JPanel tableContent = new JPanel();
        tableContent.setOpaque(false);
        tableContent.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // 1. DEALER SECTION
        JPanel dealerContainer = new JPanel(new BorderLayout(0, 6));
        dealerContainer.setOpaque(false);

        dealerScoreLabel = new JLabel("Dealer : ?", SwingConstants.CENTER);
        dealerScoreLabel.setForeground(new Color(245, 240, 220));
        dealerScoreLabel.setFont(new Font("Arial", Font.BOLD, 20));

        dealerCardsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        dealerCardsPanel.setOpaque(false);
        dealerCardsPanel.setPreferredSize(new Dimension(800, 160));

        dealerContainer.add(dealerScoreLabel, BorderLayout.NORTH);
        dealerContainer.add(dealerCardsPanel, BorderLayout.CENTER);

        gbc.gridy = 0;
        gbc.insets = new Insets(15, 10, 5, 10);
        tableContent.add(dealerContainer, gbc);

        // 2. CENTER FELT AREA (Spacer with outcome banner space)
        JPanel centerSpacer = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(800, 100);
            }
        };
        centerSpacer.setOpaque(false);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 0, 10);
        tableContent.add(centerSpacer, gbc);

        // 3. PLAYER SECTION
        JPanel playerContainer = new JPanel(new BorderLayout(0, 6));
        playerContainer.setOpaque(false);

        playerCardsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        playerCardsPanel.setOpaque(false);
        playerCardsPanel.setPreferredSize(new Dimension(800, 160));

        playerScoreLabel = new JLabel("Player : 0", SwingConstants.CENTER);
        playerScoreLabel.setForeground(new Color(245, 240, 220));
        playerScoreLabel.setFont(new Font("Arial", Font.BOLD, 20));

        playerContainer.add(playerCardsPanel, BorderLayout.CENTER);
        playerContainer.add(playerScoreLabel, BorderLayout.SOUTH);

        gbc.gridy = 2;
        gbc.insets = new Insets(5, 10, 15, 10);
        tableContent.add(playerContainer, gbc);

        add(tableContent, BorderLayout.CENTER);

        // Interactive mouse click on the betting felt spot
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Rectangle bounds = getBettingSpotBounds();
                if (bounds.contains(e.getPoint())) {
                    if (onBettingSpotClicked != null && gameManager.getState() == GameState.BETTING) {
                        boolean isRight = SwingUtilities.isRightMouseButton(e);
                        onBettingSpotClicked.accept(isRight);
                    }
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Rectangle bounds = getBettingSpotBounds();
                boolean inside = bounds.contains(e.getPoint());
                if (inside != isHoveringBettingSpot) {
                    isHoveringBettingSpot = inside;
                    if (gameManager.getState() == GameState.BETTING) {
                        setCursor(inside ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    } else {
                        setCursor(Cursor.getDefaultCursor());
                    }
                    repaint();
                }
            }
        });
    }

    public void setOnBettingSpotClicked(Consumer<Boolean> listener) {
        this.onBettingSpotClicked = listener;
    }

    public TableTheme getTheme() {
        return theme;
    }

    public void setTheme(TableTheme theme) {
        if (theme != null) {
            this.theme = theme;
            repaint();
        }
    }

    public void setDealerCommentary(String text) {
        // Commentary ribbon removed for clean immersion
    }

    public void setAdvisorHint(String hint) {
        // Coach pill removed for clean immersion
    }

    public void setShowCardCount(boolean show) {
        this.showCardCount = show;
        repaint();
    }

    public boolean isShowCardCount() {
        return showCardCount;
    }

    public void setSelectedChipAmount(int amount) {
        this.selectedChipAmount = amount;
        repaint();
    }

    public int getSelectedChipAmount() {
        return selectedChipAmount;
    }

    public JPanel getDealerCardsPanel() {
        return dealerCardsPanel;
    }

    public JPanel getPlayerCardsPanel() {
        return playerCardsPanel;
    }

    public JLabel getDealerScoreLabel() {
        return dealerScoreLabel;
    }

    public JLabel getPlayerScoreLabel() {
        return playerScoreLabel;
    }

    public void setOutcomeBanner(String text, Color glowColor) {
        this.outcomeBannerText = text != null ? text : "";
        this.outcomeBannerColor = glowColor != null ? glowColor : Color.WHITE;
        this.showOutcomeBanner = !this.outcomeBannerText.isEmpty();
        repaint();
    }

    public void clearOutcomeBanner() {
        this.showOutcomeBanner = false;
        this.outcomeBannerText = "";
        repaint();
    }

    public Rectangle getBettingSpotBounds() {
        int w = getWidth();
        int h = getHeight();
        int centerX = w / 2;
        int spotY = (int) (h * 0.54);
        int spotSize = 90;
        int spotX = centerX - (spotSize / 2);
        return new Rectangle(spotX, spotY, spotSize, spotSize);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // 1. Rich Velvet Felt Radial Gradient from current theme
        float cx = w / 2.0f;
        float cy = h * 0.45f;
        float radius = Math.max(w, h) * 0.72f;
        float[] dist = { 0.0f, 0.65f, 1.0f };
        Color[] colors = theme.getFeltColors();
        RadialGradientPaint p = new RadialGradientPaint(cx, cy, radius, dist, colors);
        g2.setPaint(p);
        g2.fillRect(0, 0, w, h);

        // 2. Table Rim / Padded Leather Border
        paintTableRim(g2, w, h);

        // 3. Casino Felt Markings (Theme Arc, Rules, Watermarks)
        paintFeltMarkings(g2, w, h);

        // 4. Casino Props: Shoe and Discard Tray
        paintTableProps(g2, w, h);

        // 5. Betting Spot & 3D Chip Stacks
        paintBettingSpot(g2, w, h);

        // 6. Floating Outcome Banner
        if (showOutcomeBanner && !outcomeBannerText.isEmpty()) {
            paintOutcomeBanner(g2, w, h);
        }

        g2.dispose();
    }

    private void paintTableRim(Graphics2D g2, int w, int h) {
        int railThickness = 12;
        g2.setColor(theme.getRailWood());
        g2.fillRect(0, 0, w, railThickness);
        g2.fillRect(0, h - railThickness, w, railThickness);
        g2.fillRect(0, 0, railThickness, h);
        g2.fillRect(w - railThickness, 0, railThickness, h);

        // Inner accent trim
        g2.setColor(theme.getRailTrim());
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(railThickness, railThickness, w - (railThickness * 2), h - (railThickness * 2));
    }

    private void paintFeltMarkings(Graphics2D g2, int w, int h) {
        int centerX = w / 2;
        int arcY = (int) (h * 0.18);
        int arcW = (int) (w * 0.65);
        int arcH = (int) (h * 0.55);

        // Themed arc curve
        g2.setColor(theme.getFeltArc());
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawArc(centerX - (arcW / 2), arcY, arcW, arcH, 185, 170);

        // Dashed inner guide line
        float[] dash = { 6f, 6f };
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0f));
        g2.setColor(new Color(255, 255, 255, 35));
        g2.drawArc(centerX - (arcW / 2) + 12, arcY + 12, arcW - 24, arcH - 24, 188, 164);

        // Felt text: BLACKJACK PAYS 3 TO 2
        int textY = (int) (h * 0.44);
        g2.setFont(new Font("Georgia", Font.BOLD, 17));
        FontMetrics fm1 = g2.getFontMetrics();
        String rules1 = "BLACKJACK PAYS 3 TO 2";
        int t1X = centerX - (fm1.stringWidth(rules1) / 2);

        // Subtle shadow and theme text color
        g2.setColor(new Color(0, 0, 0, 90));
        g2.drawString(rules1, t1X + 1, textY + 1);
        g2.setColor(theme.getFeltText());
        g2.drawString(rules1, t1X, textY);

        // Felt text: Dealer must draw to 16 and stand on all 17s
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics fm2 = g2.getFontMetrics();
        String rules2 = "Dealer Must Draw to 16 and Stand on All 17s";
        int t2X = centerX - (fm2.stringWidth(rules2) / 2);

        g2.setColor(new Color(0, 0, 0, 80));
        g2.drawString(rules2, t2X + 1, textY + 22);
        g2.setColor(new Color(225, 225, 225, 160));
        g2.drawString(rules2, t2X, textY + 21);

        // Felt text: Insurance Pays 2 to 1
        String rules3 = "Insurance Pays 2 to 1";
        int t3X = centerX - (fm2.stringWidth(rules3) / 2);
        g2.drawString(rules3, t3X, textY + 39);

        // Authentic casino felt watermark & creator stamp (cryptographically locked)
        g2.setFont(new Font("Georgia", Font.BOLD, 10));
        FontMetrics fmWatermark = g2.getFontMetrics();
        String watermark = WatermarkProtection.getWatermarkFelt();
        int wmX = centerX - (fmWatermark.stringWidth(watermark) / 2);
        int wmY = textY + 58;
        g2.setColor(new Color(0, 0, 0, 50));
        g2.drawString(watermark, wmX + 1, wmY + 1);
        g2.setColor(new Color(212, 175, 55, 75));
        g2.drawString(watermark, wmX, wmY);
    }

    private void paintTableProps(Graphics2D g2, int w, int h) {
        Deck deck = gameManager.getDeck();
        int remaining = deck != null ? deck.getRemainingCards() : 312;
        int total = deck != null ? deck.getTotalCards() : 312;

        // 1. DEALER SHOE (Top Right)
        int shoeW = 154;
        int shoeH = 50;
        int shoeX = w - shoeW - 24;
        int shoeY = 20;

        // Drop shadow
        g2.setColor(new Color(0, 0, 0, 95));
        g2.fillRoundRect(shoeX + 2, shoeY + 3, shoeW, shoeH, 10, 10);

        // Container background gradient
        GradientPaint shoeBg = new GradientPaint(
            shoeX, shoeY, new Color(24, 28, 34, 240),
            shoeX, shoeY + shoeH, new Color(14, 16, 20, 240)
        );
        g2.setPaint(shoeBg);
        g2.fillRoundRect(shoeX, shoeY, shoeW, shoeH, 10, 10);

        // Gold border
        g2.setColor(theme.getRailTrim());
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(shoeX, shoeY, shoeW, shoeH, 10, 10);

        // Acrylic Shoe Chamber Slot (left side)
        int iconX = shoeX + 8;
        int iconY = shoeY + 9;
        int iconW = 42;
        int iconH = 32;

        g2.setColor(new Color(10, 12, 16));
        g2.fillRoundRect(iconX, iconY, iconW, iconH, 4, 4);
        g2.setColor(new Color(50, 56, 68));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(iconX, iconY, iconW, iconH, 4, 4);

        // Card Stack inside shoe
        int cardX = iconX + 3;
        int cardY = iconY + 3;
        int maxStackW = 32;
        int cardH = 26;
        int currentStackW = Math.max(3, (int) (maxStackW * ((double) remaining / total)));

        // Ivory paper card body gradient
        GradientPaint cardGrad = new GradientPaint(
            cardX, cardY, new Color(245, 242, 235),
            cardX + currentStackW, cardY, new Color(228, 222, 212)
        );
        g2.setPaint(cardGrad);
        g2.fillRect(cardX, cardY, currentStackW, cardH);

        // Fine card paper edge striations
        g2.setColor(new Color(205, 200, 190));
        for (int ly = cardY + 4; ly < cardY + cardH; ly += 4) {
            g2.drawLine(cardX, ly, cardX + currentStackW - 3, ly);
        }

        // Red casino card back on face
        g2.setColor(new Color(185, 28, 38));
        g2.fillRect(cardX + currentStackW - 3, cardY, 3, cardH);
        g2.setColor(new Color(212, 175, 55));
        g2.fillRect(cardX + currentStackW - 1, cardY, 1, cardH);

        // Yellow cut card indicator (contained strictly within the card tray)
        int cutCardOffset = (int) (maxStackW * 0.25);
        if (currentStackW > cutCardOffset) {
            int cutX = cardX + cutCardOffset;
            g2.setColor(new Color(255, 210, 0));
            g2.fillRect(cutX, cardY - 1, 2, cardH + 2);
        }

        // Weighted black acrylic sliding wedge behind the cards
        int sliderX = cardX + currentStackW;
        int sliderW = (iconX + iconW - 3) - sliderX;
        if (sliderW > 2) {
            g2.setColor(new Color(26, 30, 38));
            g2.fillRect(sliderX, cardY + 2, sliderW, cardH - 4);
            g2.setColor(new Color(65, 72, 85));
            g2.fillOval(sliderX + (sliderW / 2) - 2, cardY + (cardH / 2) - 4, 4, 8);
        }

        // Shoe Info & Progress Gauge (right side)
        int textX = shoeX + 57;
        g2.setColor(new Color(245, 228, 175));
        g2.setFont(new Font("Georgia", Font.BOLD, 12));
        g2.drawString("SHOE", textX, shoeY + 18);

        g2.setFont(new Font("Arial", Font.BOLD, 11));
        g2.setColor(new Color(225, 230, 240));
        g2.drawString(remaining + " / " + total, textX + 42, shoeY + 18);

        // Penetration Progress Bar
        int barX = textX;
        int barY = shoeY + 24;
        int barW = 86;
        int barH = 5;

        g2.setColor(new Color(32, 36, 44));
        g2.fillRoundRect(barX, barY, barW, barH, 3, 3);

        int fillW = Math.max(0, (int) (barW * ((double) remaining / total)));
        Color barColor = (remaining > total * 0.25) ? new Color(52, 199, 89) : new Color(255, 179, 0);
        g2.setColor(barColor);
        g2.fillRoundRect(barX, barY, fillW, barH, 3, 3);

        // 25% cut card marker on the bar
        g2.setColor(new Color(255, 210, 0, 200));
        g2.fillRect(barX + (int) (barW * 0.25), barY - 1, 1, barH + 2);

        // Secondary text below progress bar
        if (showCardCount && deck != null) {
            int rc = deck.getRunningCount();
            double tc = deck.getTrueCount();
            String countText = String.format("RC: %+d  •  TC: %+0.1f", rc, tc);
            g2.setColor(new Color(110, 225, 255));
            g2.setFont(new Font("Arial", Font.BOLD, 10));
            g2.drawString(countText, textX, shoeY + 42);
        } else {
            int pct = deck != null ? deck.getShoePercentDealt() : 0;
            g2.setColor(new Color(160, 170, 185));
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.drawString(pct + "% Dealt  •  6 Decks", textX, shoeY + 42);
        }

        // 2. DISCARD TRAY (Top Left)
        int trayW = 132;
        int trayH = 50;
        int trayX = 24;
        int trayY = 20;

        // Drop shadow
        g2.setColor(new Color(0, 0, 0, 95));
        g2.fillRoundRect(trayX + 2, trayY + 3, trayW, trayH, 10, 10);

        // Container background
        GradientPaint trayBg = new GradientPaint(
            trayX, trayY, new Color(24, 28, 34, 230),
            trayX, trayY + trayH, new Color(14, 16, 20, 230)
        );
        g2.setPaint(trayBg);
        g2.fillRoundRect(trayX, trayY, trayW, trayH, 10, 10);

        // Border
        g2.setColor(new Color(160, 170, 185, 110));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(trayX, trayY, trayW, trayH, 10, 10);

        // Discard rack slot (left side)
        int tIconX = trayX + 8;
        int tIconY = trayY + 9;
        int tIconW = 34;
        int tIconH = 32;

        g2.setColor(new Color(10, 12, 16));
        g2.fillRoundRect(tIconX, tIconY, tIconW, tIconH, 4, 4);
        g2.setColor(new Color(50, 56, 68));
        g2.drawRoundRect(tIconX, tIconY, tIconW, tIconH, 4, 4);

        int discarded = Math.max(0, total - remaining);
        int maxDiscW = tIconW - 6;
        int discW = Math.max(0, (int) (maxDiscW * ((double) discarded / total)));
        if (discW > 0) {
            g2.setColor(new Color(175, 26, 36));
            g2.fillRect(tIconX + 3, tIconY + 4, discW, 24);
            g2.setColor(new Color(215, 210, 200));
            g2.fillRect(tIconX + 3 + discW - 1, tIconY + 4, 1, 24);
        }

        // Discard Info
        int tTextX = trayX + 48;
        g2.setColor(new Color(200, 205, 215));
        g2.setFont(new Font("Georgia", Font.BOLD, 12));
        g2.drawString("DISCARD", tTextX, trayY + 18);

        // Discard bar
        int dBarX = tTextX;
        int dBarY = trayY + 24;
        int dBarW = 74;
        int dBarH = 5;

        g2.setColor(new Color(32, 36, 44));
        g2.fillRoundRect(dBarX, dBarY, dBarW, dBarH, 3, 3);

        int dFillW = Math.max(0, (int) (dBarW * ((double) discarded / total)));
        g2.setColor(new Color(140, 150, 165));
        g2.fillRoundRect(dBarX, dBarY, dFillW, dBarH, 3, 3);

        g2.setColor(new Color(160, 170, 185));
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        g2.drawString(discarded + " Cards", tTextX, trayY + 42);
    }

    private void paintBettingSpot(Graphics2D g2, int w, int h) {
        Rectangle bounds = getBettingSpotBounds();
        int spotX = bounds.x;
        int spotY = bounds.y;
        int spotSize = bounds.width;
        int centerX = spotX + (spotSize / 2);

        boolean isBettingState = (gameManager.getState() == GameState.BETTING);

        // Hover or Active Glow
        if (isHoveringBettingSpot && isBettingState) {
            g2.setColor(new Color(255, 225, 100, 110));
            g2.setStroke(new BasicStroke(4.5f));
            g2.drawOval(spotX - 3, spotY - 3, spotSize + 6, spotSize + 6);
        } else {
            g2.setColor(new Color(212, 175, 55, 65));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(spotX, spotY, spotSize, spotSize);
        }

        // Inner circle
        g2.setColor(new Color(10, 45, 26, 150));
        g2.fillOval(spotX + 2, spotY + 2, spotSize - 4, spotSize - 4);

        g2.setColor(new Color(212, 175, 55, 190));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(spotX + 4, spotY + 4, spotSize - 8, spotSize - 8);

        int currentBet = gameManager.getCurrentBet();
        if (currentBet <= 0) {
            g2.setFont(new Font("Arial", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            String s1 = "CLICK TO BET";
            String s2 = isHoveringBettingSpot ? "+$" + selectedChipAmount + " / CLICK" : "HERE";
            g2.setColor(new Color(225, 195, 85, 200));
            g2.drawString(s1, centerX - (fm.stringWidth(s1) / 2), spotY + 42);
            g2.drawString(s2, centerX - (fm.stringWidth(s2) / 2), spotY + 56);
        } else {
            // 3D Chip Stack visualization
            paintChipStack(g2, centerX, spotY + 46, currentBet);

            // Bet amount badge
            String betText = "$" + currentBet;
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int badgeW = fm.stringWidth(betText) + 16;
            int badgeH = 22;
            int badgeX = centerX - (badgeW / 2);
            int badgeY = spotY + spotSize - 12;

            g2.setColor(new Color(15, 15, 15, 235));
            g2.fillRoundRect(badgeX, badgeY, badgeW, badgeH, 12, 12);
            g2.setColor(new Color(212, 175, 55));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(badgeX, badgeY, badgeW, badgeH, 12, 12);

            g2.setColor(Color.WHITE);
            g2.drawString(betText, centerX - (fm.stringWidth(betText) / 2), badgeY + 16);
        }
    }

    private void paintChipStack(Graphics2D g2, int cx, int baseY, int totalBet) {
        List<ChipInfo> chips = new ArrayList<>();
        int remainder = totalBet;

        ChipInfo[] palette = {
                new ChipInfo(500, new Color(125, 40, 165), new Color(245, 175, 45), new Color(255, 225, 115),
                        new Color(55, 15, 75)),
                new ChipInfo(100, new Color(28, 30, 36), new Color(212, 175, 55), new Color(255, 215, 75),
                        new Color(14, 15, 18)),
                new ChipInfo(50, new Color(215, 38, 45), Color.WHITE, Color.WHITE, new Color(95, 16, 20)),
                new ChipInfo(25, new Color(24, 135, 70), Color.WHITE, Color.WHITE, new Color(12, 60, 32)),
                new ChipInfo(10, new Color(30, 100, 210), Color.WHITE, Color.WHITE, new Color(16, 45, 95))
        };

        for (ChipInfo info : palette) {
            while (remainder >= info.denom && chips.size() < 10) {
                chips.add(info);
                remainder -= info.denom;
            }
        }

        if (chips.isEmpty())
            return;

        if (chips.size() <= 5) {
            renderSingleChipStack(g2, cx, baseY, chips);
        } else {
            int mid = (chips.size() + 1) / 2;
            List<ChipInfo> leftStack = chips.subList(0, mid);
            List<ChipInfo> rightStack = chips.subList(mid, chips.size());
            renderSingleChipStack(g2, cx - 16, baseY, leftStack);
            renderSingleChipStack(g2, cx + 16, baseY, rightStack);
        }
    }

    private void renderSingleChipStack(Graphics2D g2, int cx, int baseY, List<ChipInfo> stack) {
        if (stack.isEmpty())
            return;

        int chipW = 48;
        int chipH = 10;
        int layerOffset = 5;

        // 1. Soft contact shadow on the felt
        g2.setColor(new Color(5, 20, 10, 130));
        g2.fillOval(cx - 26, baseY + 6, 52, 14);

        // 2. Draw each chip cylinder in the stack from bottom to top
        for (int i = 0; i < stack.size(); i++) {
            ChipInfo chip = stack.get(i);
            int x = cx - (chipW / 2);
            int y = baseY - (i * layerOffset);

            // Clean 3D cylinder slice
            Color cLight = blend(chip.color, Color.WHITE, 0.15f);
            Color cDark = blend(chip.color, Color.BLACK, 0.25f);
            g2.setPaint(new LinearGradientPaint(x, y, x + chipW, y,
                    new float[] { 0.0f, 0.3f, 0.7f, 1.0f },
                    new Color[] { cDark, cLight, chip.color, cDark }));
            g2.fillRoundRect(x, y + 2, chipW, chipH, 4, 4);

            // Clean vertical edge stripe markers
            g2.setColor(chip.stripeColor);
            g2.fillRect(x + 10, y + 2, 4, chipH);
            g2.fillRect(x + chipW - 14, y + 2, 4, chipH);

            // Bottom edge shadow line
            g2.setColor(new Color(0, 0, 0, 70));
            g2.drawLine(x + 1, y + chipH + 1, x + chipW - 2, y + chipH + 1);

            // Shadow on chip underneath
            if (i < stack.size() - 1) {
                g2.setColor(new Color(0, 0, 0, 80));
                g2.fillOval(x + 2, y, chipW - 4, 6);
            }
        }

        // 3. Top surface of the topmost chip (visible at 2.5D angle as an ellipse)
        ChipInfo topChip = stack.get(stack.size() - 1);
        int topY = baseY - ((stack.size() - 1) * layerOffset);
        int ellipseW = chipW;
        int ellipseH = 20;
        int topEllipseY = topY - 4;
        int topX = cx - (ellipseW / 2);

        // Base Ellipse
        g2.setColor(topChip.color);
        g2.fillOval(topX, topEllipseY, ellipseW, ellipseH);

        // Edge stripe tabs on top ellipse
        g2.setColor(topChip.stripeColor);
        g2.setStroke(new BasicStroke(3.0f));
        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(45.0 + i * 90.0);
            int ex1 = (int) (cx + (ellipseW * 0.36) * Math.cos(angle));
            int ey1 = (int) (topEllipseY + (ellipseH * 0.5) + (ellipseH * 0.36) * Math.sin(angle));
            int ex2 = (int) (cx + (ellipseW * 0.48) * Math.cos(angle));
            int ey2 = (int) (topEllipseY + (ellipseH * 0.5) + (ellipseH * 0.48) * Math.sin(angle));
            g2.drawLine(ex1, ey1, ex2, ey2);
        }

        // Gold Ring & Inlay
        int goldW = (int) (ellipseW * 0.64);
        int goldH = (int) (ellipseH * 0.64);
        int goldX = cx - goldW / 2;
        int goldY = topEllipseY + (ellipseH - goldH) / 2;

        g2.setColor(topChip.inlayColor);
        g2.fillOval(goldX, goldY, goldW, goldH);

        g2.setColor(new Color(212, 175, 55));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(goldX, goldY, goldW, goldH);

        // Denomination Text
        String label = "$" + topChip.denom;
        g2.setFont(new Font("Arial", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        int tx = cx - (fm.stringWidth(label) / 2);
        int ty = topEllipseY + (ellipseH / 2) + (fm.getAscent() / 2) - 1;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.drawString(label, tx + 1, ty + 1);
        g2.setColor(topChip.textColor);
        g2.drawString(label, tx, ty);
    }

    private static Color blend(Color c1, Color c2, float ratio) {
        float iRatio = 1.0f - ratio;
        int r = Math.min(255, Math.max(0, (int) (c1.getRed() * iRatio + c2.getRed() * ratio)));
        int g = Math.min(255, Math.max(0, (int) (c1.getGreen() * iRatio + c2.getGreen() * ratio)));
        int b = Math.min(255, Math.max(0, (int) (c1.getBlue() * iRatio + c2.getBlue() * ratio)));
        return new Color(r, g, b, c1.getAlpha());
    }

    private void paintOutcomeBanner(Graphics2D g2, int w, int h) {
        int centerX = w / 2;
        int bannerY = (int) (h * 0.43);

        g2.setFont(new Font("Arial", Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(outcomeBannerText);
        int bannerW = textW + 60;
        int bannerH = 48;
        int bannerX = centerX - (bannerW / 2);

        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRoundRect(bannerX + 3, bannerY + 4, bannerW, bannerH, 24, 24);

        g2.setColor(new Color(15, 18, 22, 245));
        g2.fillRoundRect(bannerX, bannerY, bannerW, bannerH, 24, 24);

        g2.setColor(outcomeBannerColor);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(bannerX, bannerY, bannerW, bannerH, 24, 24);

        int tx = centerX - (textW / 2);
        int ty = bannerY + ((bannerH - fm.getHeight()) / 2) + fm.getAscent();

        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(outcomeBannerText, tx + 1, ty + 1);

        g2.setColor(outcomeBannerColor);
        g2.drawString(outcomeBannerText, tx, ty);
    }

    private static class ChipInfo {
        final int denom;
        final Color color;
        final Color stripeColor;
        final Color textColor;
        final Color inlayColor;

        ChipInfo(int denom, Color color, Color stripeColor, Color textColor, Color inlayColor) {
            this.denom = denom;
            this.color = color;
            this.stripeColor = stripeColor;
            this.textColor = textColor;
            this.inlayColor = inlayColor;
        }
    }
}
