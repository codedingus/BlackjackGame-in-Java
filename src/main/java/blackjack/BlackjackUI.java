package blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings({ "serial", "this-escape" })
public class BlackjackUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient GameManager gameManager;
    private final transient SoundManager soundManager;

    private JLabel tokenLabel;
    private JLabel betLabel;
    private JLabel dealerScoreLabel;
    private JLabel playerScoreLabel;
    private JLabel statusLabel;
    private JLabel statsLabel;

    private JPanel dealerCardsPanel;
    private JPanel playerCardsPanel;
    private CasinoTablePanel tablePanel;

    private ChipButton chip10;
    private ChipButton chip25;
    private ChipButton chip50;
    private ChipButton chip100;
    private ChipButton chip500;
    private int selectedChipAmount = 50;

    private RoundedButton clearBetButton;
    private RoundedButton doubleBetButton;
    private RoundedButton allInButton;
    private RoundedButton rebetButton;
    private RoundedButton dealButton;

    private RoundedButton hitButton;
    private RoundedButton standButton;
    private RoundedButton doubleDownButton;
    private RoundedButton insuranceButton;
    private RoundedButton surrenderButton;

    private RoundedButton newHandButton;
    private RoundedButton rebetDealButton;

    private HeaderButton leaveButton;
    private HeaderButton userButton;
    private HeaderButton themeButton;
    private HeaderButton historyButton;
    private HeaderButton achievementsButton;
    private HeaderButton rebuyButton;
    private HeaderButton rulesButton;
    private HeaderButton soundButton;

    private boolean isAnimating = false;
    private boolean hideDealerHoleCard = true;

    public BlackjackUI() {
        this.gameManager = new GameManager(UserManager.getInstance().getActivePlayer());
        this.soundManager = SoundManager.getInstance();

        initializeUI();
        setupKeyBindings();
        updateUIState();
    }

    private void initializeUI() {
        setTitle("Black Jack");
        setSize(1400, 880);
        setMinimumSize(new Dimension(1100, 740));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        Image icon = Main.getAppIcon();
        if (icon != null) {
            setIconImage(icon);
        }

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(6, 45, 24));

        // 1. TOP HEADER PANEL (Clean stats, chips, and utility controls)
        JPanel topPanel = createTopPanel();

        // 2. CENTER FELT CASINO TABLE (Pure casino felt, cards, and chips)
        tablePanel = new CasinoTablePanel(gameManager);
        dealerCardsPanel = tablePanel.getDealerCardsPanel();
        playerCardsPanel = tablePanel.getPlayerCardsPanel();
        dealerScoreLabel = tablePanel.getDealerScoreLabel();
        playerScoreLabel = tablePanel.getPlayerScoreLabel();

        // Interactive mouse click on the felt betting circle
        tablePanel.setOnBettingSpotClicked(isRightClick -> {
            if (isAnimating || gameManager.getState() != GameState.BETTING)
                return;
            if (isRightClick) {
                clearBet();
            } else {
                addBet(selectedChipAmount);
            }
            updateUIState();
        });

        // 3. BOTTOM CONTROL PANEL (Chips & Clean Action Buttons)
        JPanel bottomPanel = createBottomPanel();

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(15, 0));
        topPanel.setBackground(new Color(12, 16, 22));
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(212, 175, 55, 180)),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));

        // Left: Game Title, Leave Table, & Active User
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JLabel title = new JLabel("BLACK JACK");
        title.setForeground(new Color(245, 220, 120));
        title.setFont(new Font("Georgia", Font.BOLD, 17));

        leaveButton = new HeaderButton("LEAVE", HeaderButton.HeaderTheme.RED);
        leaveButton.setToolTipText("Leave table and return to main menu (Esc)");
        leaveButton.addActionListener(e -> promptLeaveTable());

        userButton = new HeaderButton("USER: " + gameManager.getPlayer().getName(), HeaderButton.HeaderTheme.BLUE);
        userButton.setToolTipText("Switch or manage user profiles");
        userButton.addActionListener(e -> openUserDialog());

        leftPanel.add(title);
        leftPanel.add(leaveButton);
        leftPanel.add(userButton);

        // Center: Compact Session Stats (clean spacing, zero text clipping)
        statsLabel = new JLabel("Hands: 0   W: 0  L: 0  P: 0   Session: $0", SwingConstants.CENTER);
        statsLabel.setForeground(new Color(195, 205, 220));
        statsLabel.setFont(new Font("Arial", Font.BOLD, 11));

        // Right: Bankroll Capsules and Header Pills
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightPanel.setOpaque(false);

        tokenLabel = new JLabel("CHIPS: $1,000");
        tokenLabel.setForeground(new Color(255, 225, 95));
        tokenLabel.setFont(new Font("Arial", Font.BOLD, 13));
        JPanel tokenBadge = createCapsuleBadge(tokenLabel, new Color(212, 175, 55, 180), new Color(30, 26, 16, 220));

        betLabel = new JLabel("BET: $0");
        betLabel.setForeground(new Color(110, 235, 255));
        betLabel.setFont(new Font("Arial", Font.BOLD, 13));
        JPanel betBadge = createCapsuleBadge(betLabel, new Color(75, 180, 240, 180), new Color(14, 26, 36, 220));

        themeButton = new HeaderButton("THEME", HeaderButton.HeaderTheme.GREEN);
        themeButton.setToolTipText("Cycle table felt color theme");
        themeButton.addActionListener(e -> cycleTableTheme());

        historyButton = new HeaderButton("HISTORY", HeaderButton.HeaderTheme.PURPLE);
        historyButton.setToolTipText("View session hand history");
        historyButton.addActionListener(e -> openHistoryDialog());

        achievementsButton = new HeaderButton("TROPHIES", HeaderButton.HeaderTheme.GOLD);
        achievementsButton.setToolTipText("View casino achievements and milestones");
        achievementsButton.addActionListener(e -> showAchievementsDialog());

        rebuyButton = new HeaderButton("REBUY", HeaderButton.HeaderTheme.GREEN);
        rebuyButton.setToolTipText("Reload +$1,000 chips");
        rebuyButton.addActionListener(e -> rebuyTokens());

        rulesButton = new HeaderButton("RULES", HeaderButton.HeaderTheme.DARK);
        rulesButton.setToolTipText("View Blackjack rules and payouts");
        rulesButton.addActionListener(e -> showRulesDialog());

        soundButton = new HeaderButton("SOUND: ON", HeaderButton.HeaderTheme.DARK);
        soundButton.setToolTipText("Toggle sound effects");
        soundButton.addActionListener(e -> toggleSound());

        rightPanel.add(tokenBadge);
        rightPanel.add(betBadge);
        rightPanel.add(Box.createHorizontalStrut(4));
        rightPanel.add(themeButton);
        rightPanel.add(historyButton);
        rightPanel.add(achievementsButton);
        rightPanel.add(rebuyButton);
        rightPanel.add(rulesButton);
        rightPanel.add(soundButton);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(statsLabel, BorderLayout.CENTER);
        topPanel.add(rightPanel, BorderLayout.EAST);

        return topPanel;
    }

    private JPanel createCapsuleBadge(JLabel label, Color borderColor, Color bgColor) {
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int arc = 14;

                g2.setColor(bgColor);
                g2.fillRoundRect(1, 1, w - 2, h - 3, arc, arc);

                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(1, 1, w - 3, h - 4, arc, arc);

                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.add(label);
        return badge;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(15, 20, 26));
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(212, 175, 55)),
                BorderFactory.createEmptyBorder(10, 18, 12, 18)));

        // Status banner (single, clean line)
        statusLabel = new JLabel("Place Your Bet", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(245, 235, 200));
        statusLabel.setFont(new Font("Georgia", Font.BOLD, 17));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        // Chips and Action Controls
        JPanel controlsPanel = new JPanel(new BorderLayout(20, 0));
        controlsPanel.setOpaque(false);

        // Left side: Chips ($10, $25, $50, $100, $500)
        JPanel chipsContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        chipsContainer.setOpaque(false);

        chip10 = new ChipButton(10);
        chip25 = new ChipButton(25);
        chip50 = new ChipButton(50);
        chip100 = new ChipButton(100);
        chip500 = new ChipButton(500);

        chipsContainer.add(chip10);
        chipsContainer.add(chip25);
        chipsContainer.add(chip50);
        chipsContainer.add(chip100);
        chipsContainer.add(chip500);

        // Center / Right: Pure, Clean Action Buttons
        JPanel actionContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionContainer.setOpaque(false);

        // Betting actions
        clearBetButton = new RoundedButton("CLEAR", RoundedButton.ButtonTheme.RED);
        doubleBetButton = new RoundedButton("2X", RoundedButton.ButtonTheme.GOLD);
        allInButton = new RoundedButton("ALL IN", RoundedButton.ButtonTheme.GOLD);
        rebetButton = new RoundedButton("REBET", RoundedButton.ButtonTheme.BLUE);
        dealButton = new RoundedButton("DEAL", RoundedButton.ButtonTheme.GREEN);

        // Playing actions
        hitButton = new RoundedButton("HIT", RoundedButton.ButtonTheme.GREEN);
        standButton = new RoundedButton("STAND", RoundedButton.ButtonTheme.RED);
        doubleDownButton = new RoundedButton("DOUBLE DOWN", RoundedButton.ButtonTheme.GOLD);
        insuranceButton = new RoundedButton("INSURANCE", RoundedButton.ButtonTheme.BLUE);
        surrenderButton = new RoundedButton("SURRENDER", RoundedButton.ButtonTheme.DARK);

        // Round Over actions
        newHandButton = new RoundedButton("NEW HAND", RoundedButton.ButtonTheme.GREEN);
        rebetDealButton = new RoundedButton("REBET & DEAL", RoundedButton.ButtonTheme.BLUE);

        actionContainer.add(clearBetButton);
        actionContainer.add(doubleBetButton);
        actionContainer.add(allInButton);
        actionContainer.add(rebetButton);
        actionContainer.add(dealButton);

        actionContainer.add(hitButton);
        actionContainer.add(standButton);
        actionContainer.add(doubleDownButton);
        actionContainer.add(insuranceButton);
        actionContainer.add(surrenderButton);

        actionContainer.add(newHandButton);
        actionContainer.add(rebetDealButton);

        controlsPanel.add(chipsContainer, BorderLayout.WEST);
        controlsPanel.add(actionContainer, BorderLayout.EAST);

        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(controlsPanel, BorderLayout.CENTER);

        setupListeners();
        setSelectedChipAmount(50);
        return bottomPanel;
    }

    private void setSelectedChipAmount(int amount) {
        this.selectedChipAmount = amount;
        if (chip10 != null)
            chip10.setSelectedChip(amount == 10);
        if (chip25 != null)
            chip25.setSelectedChip(amount == 25);
        if (chip50 != null)
            chip50.setSelectedChip(amount == 50);
        if (chip100 != null)
            chip100.setSelectedChip(amount == 100);
        if (chip500 != null)
            chip500.setSelectedChip(amount == 500);
        if (tablePanel != null)
            tablePanel.setSelectedChipAmount(amount);
    }

    private void setupListeners() {
        chip10.addActionListener(e -> {
            setSelectedChipAmount(10);
            addBet(10);
        });
        chip25.addActionListener(e -> {
            setSelectedChipAmount(25);
            addBet(25);
        });
        chip50.addActionListener(e -> {
            setSelectedChipAmount(50);
            addBet(50);
        });
        chip100.addActionListener(e -> {
            setSelectedChipAmount(100);
            addBet(100);
        });
        chip500.addActionListener(e -> {
            setSelectedChipAmount(500);
            addBet(500);
        });

        clearBetButton.addActionListener(e -> clearBet());
        doubleBetButton.addActionListener(e -> doubleBet());
        allInButton.addActionListener(e -> allIn());
        rebetButton.addActionListener(e -> rebet());
        dealButton.addActionListener(e -> startAnimatedDeal());

        hitButton.addActionListener(e -> hit());
        standButton.addActionListener(e -> stand());
        doubleDownButton.addActionListener(e -> doubleDown());
        insuranceButton.addActionListener(e -> takeInsurance());
        surrenderButton.addActionListener(e -> surrender());

        newHandButton.addActionListener(e -> startNewHand());
        rebetDealButton.addActionListener(e -> rebetAndDeal());
    }

    private void setupKeyBindings() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        bindKey(im, am, "H", "act_hit", () -> {
            if (hitButton.isEnabled() && hitButton.isVisible())
                hit();
        });
        bindKey(im, am, "S", "act_stand", () -> {
            if (standButton.isEnabled() && standButton.isVisible())
                stand();
        });
        bindKey(im, am, "D", "act_double", () -> {
            if (doubleDownButton.isEnabled() && doubleDownButton.isVisible())
                doubleDown();
        });
        bindKey(im, am, "U", "act_surrender", () -> {
            if (surrenderButton.isEnabled() && surrenderButton.isVisible())
                surrender();
        });
        bindKey(im, am, "I", "act_insurance", () -> {
            if (insuranceButton.isEnabled() && insuranceButton.isVisible())
                takeInsurance();
        });
        bindKey(im, am, "C", "act_clear", () -> {
            if (clearBetButton.isEnabled() && clearBetButton.isVisible())
                clearBet();
        });
        bindKey(im, am, "A", "act_allin", () -> {
            if (allInButton.isEnabled() && allInButton.isVisible())
                allIn();
        });
        bindKey(im, am, "R", "act_rebet", () -> {
            if (rebetDealButton.isEnabled() && rebetDealButton.isVisible()) {
                rebetAndDeal();
            } else if (rebetButton.isEnabled() && rebetButton.isVisible()) {
                rebet();
            }
        });
        bindKey(im, am, "SPACE", "act_space", this::handleSpaceOrEnter);
        bindKey(im, am, "ENTER", "act_enter", this::handleSpaceOrEnter);
        bindKey(im, am, "ESCAPE", "act_esc", this::handleEscape);

        bindKey(im, am, "M", "act_sound", this::toggleSound);
        bindKey(im, am, "T", "act_theme", this::cycleTableTheme);

        bindKey(im, am, "1", "chip_1", () -> {
            if (chip10.isEnabled()) {
                setSelectedChipAmount(10);
                addBet(10);
            }
        });
        bindKey(im, am, "2", "chip_2", () -> {
            if (doubleBetButton.isEnabled() && doubleBetButton.isVisible()) {
                doubleBet();
            } else if (chip25.isEnabled()) {
                setSelectedChipAmount(25);
                addBet(25);
            }
        });
        bindKey(im, am, "3", "chip_3", () -> {
            if (chip50.isEnabled()) {
                setSelectedChipAmount(50);
                addBet(50);
            }
        });
        bindKey(im, am, "4", "chip_4", () -> {
            if (chip100.isEnabled()) {
                setSelectedChipAmount(100);
                addBet(100);
            }
        });
        bindKey(im, am, "5", "chip_5", () -> {
            if (chip500.isEnabled()) {
                setSelectedChipAmount(500);
                addBet(500);
            }
        });
    }

    private void bindKey(InputMap im, ActionMap am, String keyStroke, String actionKey, Runnable action) {
        im.put(KeyStroke.getKeyStroke(keyStroke), actionKey);
        am.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void handleSpaceOrEnter() {
        if (dealButton.isEnabled() && dealButton.isVisible()) {
            startAnimatedDeal();
        } else if (rebetDealButton.isEnabled() && rebetDealButton.isVisible()) {
            rebetAndDeal();
        } else if (newHandButton.isEnabled() && newHandButton.isVisible()) {
            startNewHand();
        }
    }

    private void handleEscape() {
        if (clearBetButton.isEnabled() && clearBetButton.isVisible()) {
            clearBet();
        } else {
            promptLeaveTable();
        }
    }

    private void clearBet() {
        soundManager.playClick();
        gameManager.clearBet();
        updateUIState();
    }

    private void doubleBet() {
        soundManager.playChipShuffle();
        gameManager.doubleBet();
        updateUIState();
    }

    private void allIn() {
        soundManager.playChipShuffle();
        gameManager.allIn();
        updateUIState();
    }

    private void rebet() {
        soundManager.playChip();
        gameManager.rebet();
        updateUIState();
    }

    private void startNewHand() {
        soundManager.playClick();
        tablePanel.clearOutcomeBanner();
        gameManager.startNewRound();
        updateUIState();
    }

    private void rebetAndDeal() {
        tablePanel.clearOutcomeBanner();
        gameManager.startNewRound();
        if (gameManager.rebet()) {
            startAnimatedDeal();
        } else {
            updateUIState();
        }
    }

    private void addBet(int amount) {
        if (isAnimating)
            return;
        if (gameManager.addBet(amount)) {
            soundManager.playChip();
            updateUIState();
        }
    }

    private void takeInsurance() {
        if (isAnimating || !gameManager.canTakeInsurance())
            return;
        soundManager.playChip();
        gameManager.takeInsurance();
        updateUIState();
    }

    private void rebuyTokens() {
        soundManager.playChip();
        gameManager.rebuy(1000);
        updateUIState();
        CasinoDialog.showMessage(this, "REBUY", "The Casino Cashier credited +$1,000 chips to your bankroll.");
    }

    private void toggleSound() {
        soundManager.toggleMute();
        soundButton.setText(soundManager.isMuted() ? "SOUND: OFF" : "SOUND: ON");
    }

    private void cycleTableTheme() {
        TableTheme next = tablePanel.getTheme().next();
        tablePanel.setTheme(next);
        soundManager.playClick();
    }

    private void openHistoryDialog() {
        soundManager.playClick();
        new HistoryDialog(this, gameManager).setVisible(true);
    }

    private void showRulesDialog() {
        soundManager.playClick();
        CasinoDialog.showRules(this);
    }

    private void openUserDialog() {
        soundManager.playClick();
        new UserDialog(this, this::onUserChanged).setVisible(true);
    }

    private void promptLeaveTable() {
        if (isAnimating)
            return;
        soundManager.playClick();
        boolean confirm = CasinoDialog.showConfirm(this,
                "LEAVE TABLE",
                "Are you sure you want to stop this game and return to the main menu?",
                "LEAVE TABLE", "STAY");
        if (confirm) {
            dispose();
            new UserSelectFrame();
        }
    }

    private void onUserChanged() {
        Player newActive = UserManager.getInstance().getActivePlayer();
        gameManager.setPlayer(newActive);
        tablePanel.clearOutcomeBanner();
        updateUIState();
    }

    // --- ANIMATED GAMEPLAY FLOWS ---

    private void startAnimatedDeal() {
        if (isAnimating)
            return;
        if (gameManager.getCurrentBet() <= 0) {
            statusLabel.setText("Place a bet first");
            return;
        }

        tablePanel.clearOutcomeBanner();
        isAnimating = true;
        hideDealerHoleCard = true;
        updateUIState();

        if (!gameManager.dealCards()) {
            isAnimating = false;
            updateUIState();
            return;
        }

        Timer dealTimer = new Timer(150, null);
        final int[] step = { 0 };

        dealTimer.addActionListener(e -> {
            soundManager.playCardSlide();
            step[0]++;

            renderPartialDeal(step[0]);

            if (step[0] >= 4) {
                dealTimer.stop();
                isAnimating = false;

                if (gameManager.isRoundOver()) {
                    hideDealerHoleCard = false;
                    resolveRoundOutcome(gameManager.getRoundResult());
                } else {
                    statusLabel.setText("Your Turn");
                }
                updateUIState();
            }
        });

        dealTimer.setInitialDelay(50);
        dealTimer.start();
    }

    private void renderPartialDeal(int cardsDealt) {
        dealerCardsPanel.removeAll();
        playerCardsPanel.removeAll();

        ArrayList<Card> pCards = gameManager.getPlayerHand() != null ? gameManager.getPlayerHand().getCards()
                : new ArrayList<>();
        ArrayList<Card> dCards = gameManager.getDealerHand() != null ? gameManager.getDealerHand().getCards()
                : new ArrayList<>();

        if (cardsDealt >= 1 && pCards.size() > 0) {
            CardPanel cp = new CardPanel(pCards.get(0), false);
            playerCardsPanel.add(cp);
            cp.animateSlideIn();
        }
        if (cardsDealt >= 2 && dCards.size() > 0) {
            CardPanel cp = new CardPanel(dCards.get(0), false);
            dealerCardsPanel.add(cp);
            cp.animateSlideIn();
            dealerScoreLabel.setText("Dealer : " + dCards.get(0).getValue());
        }
        if (cardsDealt >= 3 && pCards.size() > 1) {
            CardPanel cp = new CardPanel(pCards.get(1), false);
            playerCardsPanel.add(cp);
            cp.animateSlideIn();
            playerScoreLabel.setText("Player : " + gameManager.getPlayerHand().getDisplayScore());
        }
        if (cardsDealt >= 4 && dCards.size() > 1) {
            CardPanel cp = new CardPanel(dCards.get(1), true);
            dealerCardsPanel.add(cp);
            cp.animateSlideIn();
        }

        dealerCardsPanel.revalidate();
        dealerCardsPanel.repaint();
        playerCardsPanel.revalidate();
        playerCardsPanel.repaint();
    }

    private void hit() {
        if (isAnimating || gameManager.getState() != GameState.PLAYING)
            return;

        soundManager.playCardSnap();
        gameManager.hit();

        Hand pH = gameManager.getPlayerHand();
        int pVal = pH.getValue();

        if (gameManager.isPlayerBusted()) {
            soundManager.playBust();
            hideDealerHoleCard = false;
            resolveRoundOutcome("BUST! Dealer Wins");
        } else if (pVal == 21) {
            stand();
            return;
        }

        updateUIState();
    }

    private void stand() {
        if (isAnimating || gameManager.getState() != GameState.PLAYING)
            return;

        isAnimating = true;
        hideDealerHoleCard = false;
        soundManager.playCardFlip();
        statusLabel.setText("Dealer's Turn");

        if (dealerCardsPanel.getComponentCount() > 1 && dealerCardsPanel.getComponent(1) instanceof CardPanel) {
            ((CardPanel) dealerCardsPanel.getComponent(1)).animateFlip();
        }

        updateUIState();

        Timer dealerTimer = new Timer(380, null);
        dealerTimer.addActionListener(e -> {
            boolean dealerNeedsMore = gameManager.dealerStep();
            soundManager.playCardSlide();

            updateUIState();

            if (!dealerNeedsMore) {
                dealerTimer.stop();
                isAnimating = false;
                resolveRoundOutcome(gameManager.getRoundResult());
                updateUIState();
            }
        });

        dealerTimer.setInitialDelay(250);
        dealerTimer.start();
    }

    private void doubleDown() {
        if (isAnimating || !gameManager.canDoubleDown())
            return;

        soundManager.playChipShuffle();
        soundManager.playCardSlide();

        boolean survived = gameManager.doubleDownDeal();
        updateUIState();

        if (!survived) {
            hideDealerHoleCard = false;
            soundManager.playBust();
            resolveRoundOutcome(gameManager.getRoundResult());
            updateUIState();
        } else {
            stand();
        }
    }

    private void surrender() {
        if (isAnimating || !gameManager.canSurrender())
            return;

        soundManager.playPush();
        gameManager.surrender();
        hideDealerHoleCard = false;
        resolveRoundOutcome(gameManager.getRoundResult());
        updateUIState();
    }

    private void resolveRoundOutcome(String result) {
        Color bannerColor;

        if (result.contains("BLACKJACK")) {
            soundManager.playBlackjack();
            bannerColor = new Color(255, 215, 0); // Gold
        } else if (result.contains("You Win") || result.contains("Dealer Busts")) {
            soundManager.playWin();
            bannerColor = new Color(60, 220, 100); // Emerald Green
        } else if (result.contains("Push")) {
            soundManager.playPush();
            bannerColor = new Color(90, 180, 255); // Sapphire Blue
        } else if (result.contains("Surrendered")) {
            soundManager.playPush();
            bannerColor = new Color(240, 180, 70); // Amber
        } else {
            soundManager.playBust();
            bannerColor = new Color(235, 60, 60); // Crimson
        }

        tablePanel.setOutcomeBanner(result, bannerColor);
        statusLabel.setText(result);

        java.util.List<Achievement> unlocked = gameManager.getNewlyUnlockedAchievements();
        if (!unlocked.isEmpty()) {
            soundManager.playAchievement();
            for (Achievement a : unlocked) {
                showAchievementNotification(a);
            }
            gameManager.clearNewlyUnlockedAchievements();
        }
    }

    private void showAchievementNotification(Achievement a) {
        Timer toastTimer = new Timer(700, e -> {
            statusLabel.setText("TROPHY UNLOCKED: " + a.getTitle() + " - " + a.getDescription());
            statusLabel.setForeground(new Color(255, 215, 80));
        });
        toastTimer.setRepeats(false);
        toastTimer.start();
    }

    private void showAchievementsDialog() {
        soundManager.playClick();
        new AchievementsDialog(this, gameManager.getPlayer()).setVisible(true);
    }

    // --- UI SYNCHRONIZATION ---

    private void updateUIState() {
        Player player = gameManager.getPlayer();

        userButton.setText("USER: " + player.getName());
        tokenLabel.setText("CHIPS: $" + player.getTokens());
        betLabel.setText("BET: $" + gameManager.getCurrentBet());

        int sessionProfit = gameManager.getSessionProfit();
        String profitStr = sessionProfit > 0 ? "+$" + sessionProfit
                : (sessionProfit < 0 ? "-$" + Math.abs(sessionProfit) : "$0");

        statsLabel.setText(
                String.format("Hands: %d   W: %d  L: %d  P: %d   Streak: %d   Session: %s",
                        player.getTotalHands(),
                        player.getWins(),
                        player.getLosses(),
                        player.getPushes(),
                        player.getWinStreak(),
                        profitStr));

        GameState state = gameManager.getState();

        if (!isAnimating) {
            renderHands();
        }

        boolean isBetting = !isAnimating && (state == GameState.BETTING);
        boolean isPlaying = !isAnimating && (state == GameState.PLAYING);
        boolean isRoundOver = !isAnimating && (state == GameState.ROUND_OVER);

        userButton.setEnabled(isBetting);
        leaveButton.setEnabled(isBetting);

        chip10.setEnabled(isBetting && player.getTokens() >= (gameManager.getCurrentBet() + 10));
        chip25.setEnabled(isBetting && player.getTokens() >= (gameManager.getCurrentBet() + 25));
        chip50.setEnabled(isBetting && player.getTokens() >= (gameManager.getCurrentBet() + 50));
        chip100.setEnabled(isBetting && player.getTokens() >= (gameManager.getCurrentBet() + 100));
        chip500.setEnabled(isBetting && player.getTokens() >= (gameManager.getCurrentBet() + 500));

        clearBetButton.setVisible(isBetting);
        clearBetButton.setEnabled(isBetting && gameManager.getCurrentBet() > 0);

        doubleBetButton.setVisible(isBetting);
        doubleBetButton.setEnabled(
                isBetting && gameManager.getCurrentBet() > 0 && player.getTokens() >= gameManager.getCurrentBet() * 2);

        allInButton.setVisible(isBetting);
        allInButton.setEnabled(isBetting && player.getTokens() > 0);

        rebetButton.setVisible(isBetting);
        rebetButton.setEnabled(isBetting && gameManager.canRebet());

        dealButton.setVisible(isBetting);
        dealButton.setEnabled(isBetting && gameManager.getCurrentBet() > 0);

        hitButton.setVisible(isPlaying);
        hitButton.setEnabled(isPlaying);

        standButton.setVisible(isPlaying);
        standButton.setEnabled(isPlaying);

        doubleDownButton.setVisible(isPlaying);
        doubleDownButton.setEnabled(isPlaying && gameManager.canDoubleDown());

        insuranceButton.setVisible(isPlaying && gameManager.canTakeInsurance());
        insuranceButton.setEnabled(isPlaying && gameManager.canTakeInsurance());

        surrenderButton.setVisible(isPlaying);
        surrenderButton.setEnabled(isPlaying && gameManager.canSurrender());

        newHandButton.setVisible(isRoundOver);
        newHandButton.setEnabled(isRoundOver);

        rebetDealButton.setVisible(isRoundOver);
        rebetDealButton.setEnabled(
                isRoundOver && player.getTokens() >= gameManager.getLastBet() && gameManager.getLastBet() > 0);

        if (isBetting) {
            if (player.getTokens() == 0 && gameManager.getCurrentBet() == 0) {
                statusLabel.setText("Out of chips — click REBUY above");
            } else if (gameManager.getCurrentBet() == 0) {
                statusLabel.setText("Place Your Bet");
            } else {
                statusLabel.setText("Bet: $" + gameManager.getCurrentBet());
            }
        }

        tablePanel.repaint();
    }

    private void renderHands() {
        dealerCardsPanel.removeAll();
        playerCardsPanel.removeAll();

        if (gameManager.getPlayerHand() != null && !gameManager.getPlayerHand().getCards().isEmpty()) {
            for (Card card : gameManager.getPlayerHand().getCards()) {
                playerCardsPanel.add(new CardPanel(card, false));
            }
            playerScoreLabel.setText("Player : " + gameManager.getPlayerHand().getDisplayScore());
        } else {
            playerScoreLabel.setText("Player : 0");
        }

        if (gameManager.getDealerHand() != null && !gameManager.getDealerHand().getCards().isEmpty()) {
            ArrayList<Card> dCards = gameManager.getDealerHand().getCards();
            boolean hideSecond = hideDealerHoleCard && (gameManager.getState() == GameState.PLAYING);

            for (int i = 0; i < dCards.size(); i++) {
                boolean isHole = (i == 1) && hideSecond;
                dealerCardsPanel.add(new CardPanel(dCards.get(i), isHole));
            }

            if (hideSecond) {
                dealerScoreLabel.setText("Dealer : " + dCards.get(0).getValue() + " + ?");
            } else {
                dealerScoreLabel.setText("Dealer : " + gameManager.getDealerHand().getDisplayScore());
            }
        } else {
            dealerScoreLabel.setText("Dealer : ?");
        }

        dealerCardsPanel.revalidate();
        dealerCardsPanel.repaint();
        playerCardsPanel.revalidate();
        playerCardsPanel.repaint();
    }
}
