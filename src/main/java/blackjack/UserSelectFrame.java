package blackjack;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Clean and Immersive Casino Startup Screen and User Profile Launcher.
 */
@SuppressWarnings({"serial", "this-escape"})
public class UserSelectFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient UserManager userManager;
    private final transient SoundManager soundManager;

    private DefaultListModel<Player> listModel;
    private JList<Player> userList;
    private JLabel profileCountBadge;

    private ProfileDossierPanel dossierPanel;
    private RoundedButton playButton;
    private RoundedButton newButton;
    private RoundedButton resetButton;
    private RoundedButton deleteButton;
    private RoundedButton exitButton;

    public UserSelectFrame() {
        this.userManager = UserManager.getInstance();
        this.soundManager = SoundManager.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("Black Jack - Choose User Profile");
        setSize(920, 620);
        setMinimumSize(new Dimension(860, 580));
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        Image icon = Main.getAppIcon();
        if (icon != null) {
            setIconImage(icon);
        }

        // Root luxury casino felt canvas
        CasinoFeltPanel rootPanel = new CasinoFeltPanel();
        rootPanel.setLayout(new BorderLayout(0, 0));
        setContentPane(rootPanel);

        // Top Header Bar
        JPanel topHeader = createTopHeaderBar();
        rootPanel.add(topHeader, BorderLayout.NORTH);

        // Center Content: Split Column Layout
        JPanel mainContentPanel = new JPanel(new GridBagLayout());
        mainContentPanel.setOpaque(false);
        mainContentPanel.setBorder(new EmptyBorder(14, 22, 14, 22));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Left Column: Brand, Card Showcase & Selected Profile Dossier (~380px)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.44;
        gbc.insets = new Insets(0, 0, 0, 14);
        JPanel leftColumn = createLeftColumn();
        mainContentPanel.add(leftColumn, gbc);

        // Right Column: Profile Selector & Action Controls (~500px)
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.56;
        gbc.insets = new Insets(0, 14, 0, 0);
        JPanel rightColumn = createRightColumn();
        mainContentPanel.add(rightColumn, gbc);

        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        // Bottom Bar
        JPanel bottomBar = createBottomBar();
        rootPanel.add(bottomBar, BorderLayout.SOUTH);

        // Initial selections
        selectActiveInList();
        updateSelectionState();

        // Keyboard navigation
        KeyAdapter globalKeyNav = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && playButton.isEnabled()) {
                    launchGame();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    System.exit(0);
                }
            }
        };
        addKeyListener(globalKeyNav);
        userList.addKeyListener(globalKeyNav);

        setVisible(true);
    }

    private JPanel createTopHeaderBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(12, 18, 22));
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(212, 175, 55));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(0, h - 1, w, h - 1);

                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(0, 40));
        bar.setBorder(new EmptyBorder(6, 22, 6, 22));

        JLabel titleLabel = new JLabel("BLACK JACK");
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 15));
        titleLabel.setForeground(new Color(245, 220, 120));

        JLabel suitsLabel = new JLabel("♠   ♥   ♦   ♣");
        suitsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        suitsLabel.setForeground(new Color(212, 175, 55, 180));

        bar.add(titleLabel, BorderLayout.WEST);
        bar.add(suitsLabel, BorderLayout.EAST);
        return bar;
    }

    private JPanel createLeftColumn() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        // 1. Branding Header
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(4, 4, 8, 4));

        JLabel brandTitle = new JLabel("BLACK JACK") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                FontMetrics fm = g2.getFontMetrics(getFont());
                int x = (w - fm.stringWidth(getText())) / 2;
                int y = ((h - fm.getHeight()) / 2) + fm.getAscent();

                // Drop shadow
                g2.setColor(new Color(0, 0, 0, 190));
                g2.drawString(getText(), x + 2, y + 2);

                // Gold gradient fill
                GradientPaint gp = new GradientPaint(
                        x, y - fm.getAscent(), new Color(255, 235, 140),
                        x, y, new Color(205, 155, 45)
                );
                g2.setPaint(gp);
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };
        brandTitle.setFont(new Font("Georgia", Font.BOLD, 36));
        brandTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandTitle.setPreferredSize(new Dimension(360, 44));
        brandTitle.setMaximumSize(new Dimension(360, 44));

        brandPanel.add(brandTitle);

        // 2. Graphical Card Showcase
        CardShowcasePanel cardShowcase = new CardShowcasePanel();
        cardShowcase.setPreferredSize(new Dimension(360, 160));

        // 3. Live Selected Profile Dossier
        dossierPanel = new ProfileDossierPanel();

        panel.add(brandPanel, BorderLayout.NORTH);

        JPanel centerStack = new JPanel(new BorderLayout(0, 10));
        centerStack.setOpaque(false);
        centerStack.add(cardShowcase, BorderLayout.NORTH);
        centerStack.add(dossierPanel, BorderLayout.CENTER);

        panel.add(centerStack, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRightColumn() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(2, 4, 8, 4));

        JLabel sectionTitle = new JLabel("PROFILES");
        sectionTitle.setFont(new Font("Georgia", Font.BOLD, 18));
        sectionTitle.setForeground(new Color(245, 225, 130));

        profileCountBadge = new JLabel("[ 0 PROFILES ]");
        profileCountBadge.setFont(new Font("Arial", Font.BOLD, 12));
        profileCountBadge.setForeground(new Color(110, 220, 150));

        headerPanel.add(sectionTitle, BorderLayout.WEST);
        headerPanel.add(profileCountBadge, BorderLayout.EAST);

        // Profiles JList
        listModel = new DefaultListModel<>();
        refreshListModel();

        userList = new JList<>(listModel);
        userList.setBackground(new Color(16, 24, 32));
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setCellRenderer(new ProfileCardRenderer());

        userList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectionState();
                soundManager.playChip();
            }
        });

        userList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && playButton.isEnabled()) {
                    launchGame();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(212, 175, 55, 140), 1),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));
        scrollPane.getViewport().setBackground(new Color(16, 24, 32));

        scrollPane.getVerticalScrollBar().setUI(new CleanScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollPane.getHorizontalScrollBar().setUI(new CleanScrollBarUI());

        // Action Deck (Toolbar + Big Play Button)
        JPanel actionDeck = new JPanel(new BorderLayout(0, 10));
        actionDeck.setOpaque(false);
        actionDeck.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel mgmtBar = new JPanel(new GridLayout(1, 3, 10, 0));
        mgmtBar.setOpaque(false);

        newButton = new RoundedButton("NEW PROFILE", RoundedButton.ButtonTheme.GREEN);
        newButton.setFont(new Font("Arial", Font.BOLD, 12));
        newButton.addActionListener(e -> {
            soundManager.playClick();
            createNewUser();
        });

        resetButton = new RoundedButton("RESET", RoundedButton.ButtonTheme.GOLD);
        resetButton.setFont(new Font("Arial", Font.BOLD, 12));
        resetButton.addActionListener(e -> {
            soundManager.playClick();
            resetSelectedUser();
        });

        deleteButton = new RoundedButton("DELETE", RoundedButton.ButtonTheme.RED);
        deleteButton.setFont(new Font("Arial", Font.BOLD, 12));
        deleteButton.addActionListener(e -> {
            soundManager.playClick();
            deleteSelectedUser();
        });

        mgmtBar.add(newButton);
        mgmtBar.add(resetButton);
        mgmtBar.add(deleteButton);

        JPanel launchRow = new JPanel(new BorderLayout(10, 0));
        launchRow.setOpaque(false);

        exitButton = new RoundedButton("EXIT", RoundedButton.ButtonTheme.DARK);
        exitButton.setPreferredSize(new Dimension(100, 48));
        exitButton.setFont(new Font("Arial", Font.BOLD, 13));
        exitButton.addActionListener(e -> {
            soundManager.playClick();
            System.exit(0);
        });

        playButton = new RoundedButton("PLAY GAME", RoundedButton.ButtonTheme.GREEN);
        playButton.setPreferredSize(new Dimension(320, 48));
        playButton.setFont(new Font("Georgia", Font.BOLD, 16));
        playButton.addActionListener(e -> launchGame());

        launchRow.add(exitButton, BorderLayout.WEST);
        launchRow.add(playButton, BorderLayout.CENTER);

        actionDeck.add(mgmtBar, BorderLayout.NORTH);
        actionDeck.add(launchRow, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionDeck, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();

                g2.setColor(new Color(12, 18, 22));
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(212, 175, 55, 100));
                g2.drawLine(0, 0, w, 0);

                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(0, 26));
        bar.setBorder(new EmptyBorder(4, 20, 4, 20));

        JLabel hintLeft = new JLabel("Click or press ENTER to play  •  ESC to exit");
        hintLeft.setFont(new Font("Arial", Font.PLAIN, 11));
        hintLeft.setForeground(new Color(160, 175, 190));

        JLabel creatorWatermark = new JLabel(WatermarkProtection.getLobbyCredit());
        creatorWatermark.setFont(new Font("Georgia", Font.ITALIC, 11));
        creatorWatermark.setForeground(new Color(212, 175, 55, 180));

        JLabel hintRight = new JLabel("Auto-Save Enabled");
        hintRight.setFont(new Font("Arial", Font.BOLD, 11));
        hintRight.setForeground(new Color(100, 200, 140));

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightGroup.setOpaque(false);
        rightGroup.add(creatorWatermark);
        rightGroup.add(hintRight);

        bar.add(hintLeft, BorderLayout.WEST);
        bar.add(rightGroup, BorderLayout.EAST);
        return bar;
    }

    private void refreshListModel() {
        listModel.clear();
        List<Player> players = userManager.getPlayers();
        for (Player p : players) {
            listModel.addElement(p);
        }
        if (profileCountBadge != null) {
            profileCountBadge.setText("[ " + players.size() + (players.size() == 1 ? " PROFILE ]" : " PROFILES ]"));
        }
    }

    private void selectActiveInList() {
        Player active = userManager.getActivePlayer();
        if (active != null) {
            for (int i = 0; i < listModel.size(); i++) {
                if (listModel.get(i).getName().equalsIgnoreCase(active.getName())) {
                    userList.setSelectedIndex(i);
                    userList.ensureIndexIsVisible(i);
                    return;
                }
            }
        }
        if (!listModel.isEmpty()) {
            userList.setSelectedIndex(0);
        }
    }

    private void updateSelectionState() {
        Player selected = userList.getSelectedValue();
        boolean hasSelection = selected != null;

        playButton.setEnabled(hasSelection);
        if (hasSelection) {
            playButton.setText("PLAY AS " + selected.getName().toUpperCase());
            dossierPanel.setPlayer(selected);
        } else {
            playButton.setText("PLAY GAME");
            dossierPanel.setPlayer(null);
        }

        deleteButton.setEnabled(hasSelection && listModel.size() > 1);
        resetButton.setEnabled(hasSelection);
    }

    private void launchGame() {
        Player selected = userList.getSelectedValue();
        if (selected != null) {
            userManager.setActivePlayer(selected.getName());
        }
        soundManager.playCardSlide();
        dispose();
        new BlackjackUI();
    }

    private void createNewUser() {
        String name = CasinoDialog.showInput(this, "NEW PROFILE", "Enter name for new profile:");
        if (name == null) return;
        name = name.trim();

        if (name.isEmpty()) {
            CasinoDialog.showMessage(this, "INVALID NAME", "Profile name cannot be empty.");
            return;
        }

        if (name.length() > 20) {
            CasinoDialog.showMessage(this, "INVALID NAME", "Name must be 20 characters or fewer.");
            return;
        }

        if (userManager.playerExists(name)) {
            CasinoDialog.showMessage(this, "DUPLICATE PROFILE", "A profile with the name '" + name + "' already exists.");
            return;
        }

        Player created = userManager.createPlayer(name);
        if (created != null) {
            refreshListModel();
            selectActiveInList();
            updateSelectionState();
            soundManager.playChip();
        }
    }

    private void resetSelectedUser() {
        Player selected = userList.getSelectedValue();
        if (selected == null) return;

        boolean confirm = CasinoDialog.showConfirm(this,
                "RESET STATS",
                "Reset balance to $1,000 and clear all statistics for '" + selected.getName() + "'?",
                "RESET", "CANCEL");

        if (confirm) {
            userManager.resetPlayer(selected.getName());
            refreshListModel();
            selectActiveInList();
            updateSelectionState();
            soundManager.playClick();
        }
    }

    private void deleteSelectedUser() {
        Player selected = userList.getSelectedValue();
        if (selected == null) return;

        if (listModel.size() <= 1) {
            CasinoDialog.showMessage(this, "DELETE ERROR", "Cannot delete the only existing user profile.");
            return;
        }

        boolean confirm = CasinoDialog.showConfirm(this,
                "DELETE PROFILE",
                "Are you sure you want to delete profile '" + selected.getName() + "'?",
                "DELETE", "CANCEL");

        if (confirm) {
            userManager.deletePlayer(selected.getName());
            refreshListModel();
            selectActiveInList();
            updateSelectionState();
            soundManager.playClick();
        }
    }

    // =========================================================================
    // CUSTOM VISUAL COMPONENTS
    // =========================================================================

    /**
     * Clean luxury casino felt background panel with radial gradient.
     */
    private static class CasinoFeltPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Point center = new Point((int) (w * 0.45), (int) (h * 0.42));
            float radius = (float) Math.max(w, h) * 0.85f;
            float[] dist = {0.0f, 0.55f, 1.0f};
            Color[] colors = {
                    new Color(16, 52, 38),   // Emerald center
                    new Color(10, 32, 23),   // Deep velvet
                    new Color(5, 16, 11)     // Obsidian border
            };
            RadialGradientPaint rgp = new RadialGradientPaint(center, radius, dist, colors);
            g2.setPaint(rgp);
            g2.fillRect(0, 0, w, h);

            // Subtle suit watermark matrix
            g2.setColor(new Color(212, 175, 55, 9));
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            String[] suits = {"♠", "♥", "♦", "♣"};
            int stepX = 72;
            int stepY = 56;
            for (int y = 20; y < h; y += stepY) {
                int suitIdx = (y / stepY) % suits.length;
                for (int x = 20; x < w; x += stepX) {
                    g2.drawString(suits[(suitIdx + (x / stepX)) % suits.length], x, y);
                }
            }

            // Polished gold border
            g2.setColor(new Color(212, 175, 55, 190));
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawRect(2, 2, w - 5, h - 5);

            g2.setColor(new Color(212, 175, 55, 60));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRect(6, 6, w - 13, h - 13);

            g2.dispose();
        }
    }

    /**
     * Graphical 2D Card Showcase displaying Ace of Spades and Jack of Clubs.
     */
    private static class CardShowcasePanel extends JPanel {
        private static final long serialVersionUID = 1L;

        CardShowcasePanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int cy = h / 2 - 10;

            int cardW = 78;
            int cardH = 114;

            // Card 1: Ace of Spades (-9 degrees)
            Graphics2D gCard1 = (Graphics2D) g2.create();
            gCard1.translate(cx - 40, cy);
            gCard1.rotate(Math.toRadians(-9));
            drawPlayingCard(gCard1, -cardW / 2, -cardH / 2, cardW, cardH, "A", "♠", Color.BLACK);
            gCard1.dispose();

            // Card 2: Jack of Clubs (+11 degrees, overlapping)
            Graphics2D gCard2 = (Graphics2D) g2.create();
            gCard2.translate(cx + 36, cy + 4);
            gCard2.rotate(Math.toRadians(11));
            drawPlayingCard(gCard2, -cardW / 2, -cardH / 2, cardW, cardH, "J", "♣", Color.BLACK);
            gCard2.dispose();

            // Clean pill banner underneath
            int bannerW = 190;
            int bannerH = 22;
            int bx = (w - bannerW) / 2;
            int by = h - bannerH - 2;

            g2.setColor(new Color(14, 24, 18, 220));
            g2.fillRoundRect(bx, by, bannerW, bannerH, 11, 11);
            g2.setColor(new Color(212, 175, 55, 170));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(bx, by, bannerW, bannerH, 11, 11);

            g2.setFont(new Font("Arial", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            String bannerText = "BLACKJACK PAYS 3:2";
            int tx = bx + (bannerW - fm.stringWidth(bannerText)) / 2;
            int ty = by + ((bannerH - fm.getHeight()) / 2) + fm.getAscent();

            g2.setColor(new Color(255, 230, 130));
            g2.drawString(bannerText, tx, ty);

            g2.dispose();
        }

        private void drawPlayingCard(Graphics2D g2, int x, int y, int w, int h, String rank, String suit, Color suitColor) {
            g2.setColor(new Color(0, 0, 0, 120));
            g2.fillRoundRect(x + 3, y + 4, w, h, 10, 10);

            GradientPaint whiteGrad = new GradientPaint(
                    x, y, new Color(252, 252, 254),
                    x + w, y + h, new Color(236, 238, 242)
            );
            g2.setPaint(whiteGrad);
            g2.fillRoundRect(x, y, w, h, 10, 10);

            g2.setColor(new Color(180, 185, 195));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(x, y, w, h, 10, 10);

            g2.setColor(new Color(215, 218, 225));
            g2.drawRoundRect(x + 3, y + 3, w - 6, h - 6, 8, 8);

            g2.setColor(suitColor);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString(rank, x + 6, y + 16);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString(suit, x + 6, y + 28);

            g2.setFont(new Font("Arial", Font.BOLD, 30));
            FontMetrics fm = g2.getFontMetrics();
            int sx = x + (w - fm.stringWidth(suit)) / 2;
            int sy = y + ((h - fm.getHeight()) / 2) + fm.getAscent() + 2;
            g2.drawString(suit, sx, sy);

            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString(suit, x + w - 16, y + h - 18);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString(rank, x + w - 16, y + h - 6);
        }
    }

    /**
     * Selected profile dossier panel with real-time stats and avatar.
     */
    private static class ProfileDossierPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        private transient Player player;

        ProfileDossierPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(360, 220));
        }

        public void setPlayer(Player player) {
            this.player = player;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(12, 22, 18, 215));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);

            g2.setColor(new Color(212, 175, 55, 170));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            if (player == null) {
                g2.setColor(new Color(160, 180, 195));
                g2.setFont(new Font("Arial", Font.ITALIC, 14));
                String msg = "No profile selected";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }

            g2.setColor(new Color(212, 175, 55));
            g2.setFont(new Font("Georgia", Font.BOLD, 11));
            g2.drawString("ACTIVE PROFILE", 16, 24);

            // Circular Monogram Avatar
            int avX = 16;
            int avY = 34;
            int avSize = 48;

            GradientPaint avGrad = new GradientPaint(
                    avX, avY, new Color(38, 75, 55),
                    avX + avSize, avY + avSize, new Color(18, 38, 28)
            );
            g2.setPaint(avGrad);
            g2.fillOval(avX, avY, avSize, avSize);

            g2.setColor(new Color(212, 175, 55));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(avX, avY, avSize, avSize);

            String initial = player.getName().isEmpty() ? "P" : player.getName().substring(0, 1).toUpperCase();
            g2.setFont(new Font("Georgia", Font.BOLD, 24));
            FontMetrics fmAv = g2.getFontMetrics();
            int initX = avX + (avSize - fmAv.stringWidth(initial)) / 2;
            int initY = avY + ((avSize - fmAv.getHeight()) / 2) + fmAv.getAscent();
            g2.setColor(new Color(255, 235, 150));
            g2.drawString(initial, initX, initY);

            // Player Name
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Georgia", Font.BOLD, 20));
            g2.drawString(player.getName(), 76, 54);

            // Bankroll Badge
            String chipsText = "$" + String.format("%,d", player.getTokens()) + " CHIPS";
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fmChip = g2.getFontMetrics();
            int pillW = fmChip.stringWidth(chipsText) + 24;
            int pillH = 22;
            int pillX = 76;
            int pillY = 60;

            g2.setColor(new Color(24, 45, 34));
            g2.fillRoundRect(pillX, pillY, pillW, pillH, 11, 11);
            g2.setColor(new Color(212, 175, 55));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(pillX, pillY, pillW, pillH, 11, 11);

            g2.setColor(new Color(245, 210, 80));
            g2.fillOval(pillX + 6, pillY + 5, 12, 12);
            g2.setColor(new Color(40, 30, 10));
            g2.drawOval(pillX + 8, pillY + 7, 8, 8);

            g2.setColor(new Color(245, 220, 110));
            g2.drawString(chipsText, pillX + 22, pillY + 15);

            // Trophy Badge
            String trophyText = player.getAchievementCount() + " / 10 TROPHIES";
            int trW = fmChip.stringWidth(trophyText) + 26;
            int trX = pillX + pillW + 8;
            int trY = pillY;

            g2.setColor(new Color(36, 30, 20));
            g2.fillRoundRect(trX, trY, trW, pillH, 11, 11);
            g2.setColor(new Color(212, 175, 55, 180));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(trX, trY, trW, pillH, 11, 11);

            g2.setColor(new Color(245, 215, 90));
            g2.drawString("★", trX + 6, trY + 16);
            g2.drawString(trophyText, trX + 20, trY + 15);

            // Divider Line
            g2.setColor(new Color(212, 175, 55, 60));
            g2.drawLine(16, 96, w - 16, 96);

            // Win Rate Progress Bar
            double winRate = player.getWinRate();
            String winRateStr = String.format("Win Rate: %.1f%%", winRate);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.setColor(new Color(200, 215, 230));
            g2.drawString(winRateStr, 16, 118);

            int barX = 16;
            int barY = 126;
            int barW = w - 32;
            int barH = 10;

            g2.setColor(new Color(20, 30, 25));
            g2.fillRoundRect(barX, barY, barW, barH, 6, 6);

            int fillW = (int) Math.round((winRate / 100.0) * barW);
            if (fillW > 0) {
                GradientPaint barGrad = new GradientPaint(
                        barX, barY, new Color(46, 204, 113),
                        barX + fillW, barY, new Color(39, 174, 96)
                );
                g2.setPaint(barGrad);
                g2.fillRoundRect(barX, barY, fillW, barH, 6, 6);
            }

            g2.setColor(new Color(212, 175, 55, 80));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(barX, barY, barW, barH, 6, 6);

            // Detailed Stats
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.setColor(new Color(190, 205, 220));

            String recordText = String.format("Record: %d Wins  •  %d Losses  •  %d Pushes",
                    player.getWins(), player.getLosses(), player.getPushes());
            g2.drawString(recordText, 16, 160);

            String streakText = String.format("Current Streak: %d  |  Best Streak: %d",
                    player.getWinStreak(), player.getHighestWinStreak());
            g2.drawString(streakText, 16, 184);

            g2.dispose();
        }
    }

    /**
     * Profile Card Renderer for JList.
     */
    private class ProfileCardRenderer extends JPanel implements ListCellRenderer<Player> {
        private static final long serialVersionUID = 1L;

        private final JLabel nameLabel = new JLabel();
        private final JLabel chipsLabel = new JLabel();
        private final JLabel recordLabel = new JLabel();
        private final JLabel activeBadge = new JLabel();
        private final JLabel avatarLabel = new JLabel();
        private final JLabel selectionArrow = new JLabel();

        private boolean isSelected;

        ProfileCardRenderer() {
            setLayout(new BorderLayout(12, 6));
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setOpaque(false);

            avatarLabel.setPreferredSize(new Dimension(42, 42));
            avatarLabel.setFont(new Font("Georgia", Font.BOLD, 18));
            avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
            avatarLabel.setOpaque(false);

            JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
            centerPanel.setOpaque(false);

            JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            topRow.setOpaque(false);

            nameLabel.setFont(new Font("Georgia", Font.BOLD, 16));
            activeBadge.setFont(new Font("Arial", Font.BOLD, 10));
            activeBadge.setBorder(new EmptyBorder(2, 6, 2, 6));

            topRow.add(nameLabel);
            topRow.add(activeBadge);

            recordLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            recordLabel.setForeground(new Color(175, 190, 205));

            centerPanel.add(topRow);
            centerPanel.add(recordLabel);

            JPanel rightPanel = new JPanel(new BorderLayout(6, 0));
            rightPanel.setOpaque(false);

            chipsLabel.setFont(new Font("Arial", Font.BOLD, 15));
            chipsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            selectionArrow.setFont(new Font("Arial", Font.BOLD, 13));
            selectionArrow.setHorizontalAlignment(SwingConstants.CENTER);

            rightPanel.add(chipsLabel, BorderLayout.CENTER);
            rightPanel.add(selectionArrow, BorderLayout.EAST);

            add(avatarLabel, BorderLayout.WEST);
            add(centerPanel, BorderLayout.CENTER);
            add(rightPanel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Player> list, Player player,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            if (player == null) return this;
            this.isSelected = isSelected;

            Player active = userManager.getActivePlayer();
            boolean isActive = active != null && player.getName().equalsIgnoreCase(active.getName());

            String initial = player.getName().isEmpty() ? "P" : player.getName().substring(0, 1).toUpperCase();
            avatarLabel.setText(initial);

            nameLabel.setText(player.getName());
            chipsLabel.setText("$" + String.format("%,d", player.getTokens()));
            recordLabel.setText(String.format("Record: %dW - %dL - %dP (%.1f%%)  •  Streak: %d",
                    player.getWins(), player.getLosses(), player.getPushes(), player.getWinRate(),
                    player.getWinStreak()));

            if (isActive) {
                activeBadge.setText("[CURRENT]");
                activeBadge.setForeground(new Color(110, 235, 150));
            } else {
                activeBadge.setText("");
            }

            if (isSelected) {
                nameLabel.setForeground(new Color(255, 235, 140));
                chipsLabel.setForeground(new Color(255, 235, 140));
                selectionArrow.setText("[ READY ]");
                selectionArrow.setForeground(new Color(110, 235, 150));
            } else {
                nameLabel.setForeground(Color.WHITE);
                chipsLabel.setForeground(new Color(90, 215, 255));
                selectionArrow.setText("> SELECT");
                selectionArrow.setForeground(new Color(130, 145, 165));
            }

            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (isSelected) {
                GradientPaint selGrad = new GradientPaint(
                        0, 0, new Color(32, 62, 92),
                        w, h, new Color(18, 40, 64)
                );
                g2.setPaint(selGrad);
                g2.fillRoundRect(3, 2, w - 6, h - 4, 12, 12);

                g2.setColor(new Color(212, 175, 55));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(3, 2, w - 6, h - 4, 12, 12);

                g2.setColor(new Color(212, 175, 55, 80));
                g2.fillOval(14, 10, 42, 42);
                g2.setColor(new Color(212, 175, 55));
                g2.drawOval(14, 10, 42, 42);
            } else {
                g2.setColor(new Color(20, 28, 38));
                g2.fillRoundRect(3, 2, w - 6, h - 4, 12, 12);

                g2.setColor(new Color(42, 54, 70));
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRoundRect(3, 2, w - 6, h - 4, 12, 12);

                g2.setColor(new Color(32, 44, 58));
                g2.fillOval(14, 10, 42, 42);
                g2.setColor(new Color(70, 85, 105));
                g2.drawOval(14, 10, 42, 42);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Clean custom scroll bar UI.
     */
    private static class CleanScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(60, 80, 105);
            this.trackColor = new Color(14, 20, 28);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(212, 175, 55, 150));
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 6, 6);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(14, 20, 28));
            g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            g2.dispose();
        }
    }
}
