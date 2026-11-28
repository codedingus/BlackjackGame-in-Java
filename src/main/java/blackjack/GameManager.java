package blackjack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameManager {

    private Player player;
    private Deck deck;

    private Hand playerHand;
    private Hand dealerHand;

    private int currentBet;
    private int lastBet;
    private int insuranceBet;
    private int payoutAmount;
    private String roundResult;

    private final List<HandHistoryRecord> handHistory = new ArrayList<>();
    private int sessionProfit = 0;

    private boolean wasDoubleDown = false;
    private final List<Achievement> newlyUnlockedAchievements = new ArrayList<>();

    private GameState state;

    public GameManager() {
        this(UserManager.getInstance().getActivePlayer());
    }

    public GameManager(Player player) {
        this.player = player != null ? player : new Player("Player");
        this.deck = new Deck(6); // 6-deck casino shoe
        this.state = GameState.BETTING;
        this.currentBet = 0;
        this.lastBet = 0;
        this.insuranceBet = 0;
        this.payoutAmount = 0;
        this.roundResult = "";
    }

    public GameManager(String playerName) {
        this(new Player(playerName));
    }

    public void setPlayer(Player player) {
        if (player != null && state == GameState.BETTING) {
            this.player = player;
            this.currentBet = 0;
        }
    }

    public boolean canDoubleDown() {
        return state == GameState.PLAYING
                && playerHand != null
                && playerHand.getCards().size() == 2
                && player.getTokens() >= currentBet;
    }

    public boolean doubleDownDeal() {
        if (!canDoubleDown()) {
            return false;
        }

        player.removeTokens(currentBet);
        currentBet *= 2;
        wasDoubleDown = true;

        playerHand.addCard(deck.dealCard());

        if (playerHand.getValue() > 21) {
            player.addLoss();
            state = GameState.ROUND_OVER;
            roundResult = "BUST! Dealer Wins";
            payoutAmount = 0;
            int insDelta = resolveInsurance();
            recordHistory("BUST", -currentBet + insDelta);
            checkAchievements(false, false, true);
            UserManager.getInstance().save();
            return false;
        }

        return true;
    }

    public String doubleDown() {
        if (!canDoubleDown()) {
            return "Cannot Double Down";
        }

        boolean survived = doubleDownDeal();
        if (!survived) {
            return roundResult;
        }

        return stand();
    }

    public boolean canSurrender() {
        return state == GameState.PLAYING
                && playerHand != null
                && playerHand.getCards().size() == 2;
    }

    public String surrender() {
        if (!canSurrender()) {
            return "Cannot Surrender";
        }
        int refund = currentBet / 2;
        player.addTokens(refund);
        player.addLoss();
        state = GameState.ROUND_OVER;
        payoutAmount = refund;
        roundResult = "Surrendered: Returned $" + refund;
        int insDelta = resolveInsurance();
        recordHistory("SURRENDER", -(currentBet - refund) + insDelta);
        UserManager.getInstance().save();
        return roundResult;
    }

    public boolean canTakeInsurance() {
        return state == GameState.PLAYING
                && insuranceBet == 0
                && dealerHand != null
                && !dealerHand.getCards().isEmpty()
                && dealerHand.getCards().get(0).isAce()
                && player.getTokens() >= (currentBet / 2);
    }

    public boolean takeInsurance() {
        if (!canTakeInsurance()) {
            return false;
        }
        int cost = currentBet / 2;
        if (cost <= 0) cost = 1;
        if (!player.removeTokens(cost)) {
            return false;
        }
        insuranceBet = cost;
        return true;
    }

    public int getInsuranceBet() {
        return insuranceBet;
    }

    private int resolveInsurance() {
        if (insuranceBet <= 0) return 0;
        int delta = 0;
        if (dealerHand != null && dealerHand.isBlackjack()) {
            int payout = insuranceBet * 3;
            player.addTokens(payout);
            delta = insuranceBet * 2;
        } else {
            delta = -insuranceBet;
        }
        insuranceBet = 0;
        return delta;
    }

    private void recordHistory(String outcome, int netProfit) {
        sessionProfit += netProfit;
        String pScore = playerHand != null ? playerHand.getDisplayScore() : "-";
        String dScore = dealerHand != null ? dealerHand.getDisplayScore() : "-";
        HandHistoryRecord record = new HandHistoryRecord(player.getTotalHands(), outcome, currentBet, netProfit, pScore, dScore);
        handHistory.add(record);
        if (player != null) {
            player.addHandHistory(record);
        }
        UserManager.getInstance().save();
    }

    public boolean addBet(int amount) {
        if (state != GameState.BETTING) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }
        if (currentBet + amount > player.getTokens()) {
            return false;
        }

        currentBet += amount;
        return true;
    }

    public boolean doubleBet() {
        if (state != GameState.BETTING || currentBet <= 0) {
            return false;
        }
        if (currentBet * 2 > player.getTokens()) {
            return false;
        }
        currentBet *= 2;
        return true;
    }

    public boolean allIn() {
        if (state != GameState.BETTING || player.getTokens() <= 0) {
            return false;
        }
        currentBet = player.getTokens();
        return true;
    }

    public boolean canRebet() {
        return state == GameState.BETTING
                && lastBet > 0
                && player.getTokens() >= lastBet;
    }

    public boolean rebet() {
        if (!canRebet()) {
            return false;
        }
        currentBet = lastBet;
        return true;
    }

    public void clearBet() {
        if (state == GameState.BETTING) {
            currentBet = 0;
        }
    }

    public boolean dealCards() {
        if (currentBet <= 0) {
            return false;
        }

        if (!player.removeTokens(currentBet)) {
            return false;
        }

        lastBet = currentBet;
        payoutAmount = 0;
        roundResult = "";
        wasDoubleDown = false;

        if (deck == null) {
            deck = new Deck(6);
        }

        playerHand = new Hand();
        dealerHand = new Hand();

        playerHand.addCard(deck.dealCard());
        dealerHand.addCard(deck.dealCard());
        playerHand.addCard(deck.dealCard());
        dealerHand.addCard(deck.dealCard());

        boolean playerBJ = playerHand.isBlackjack();
        boolean dealerBJ = dealerHand.isBlackjack();

        if (playerBJ && dealerBJ) {
            player.addTokens(currentBet);
            player.addPush();
            state = GameState.ROUND_OVER;
            payoutAmount = currentBet;
            roundResult = "Push! Both have Blackjack";
            int insDelta = resolveInsurance();
            recordHistory("PUSH", 0 + insDelta);
            checkAchievements(false, true, false);
            UserManager.getInstance().save();
            return true;
        }

        if (playerBJ) {
            int profit = (int) Math.round(currentBet * 1.5);
            int totalReturn = currentBet + profit;
            player.addTokens(totalReturn);
            player.addWin();
            state = GameState.ROUND_OVER;
            payoutAmount = totalReturn;
            roundResult = "BLACKJACK! 3:2 Payout! (+$" + profit + ")";
            int insDelta = resolveInsurance();
            recordHistory("BLACKJACK", profit + insDelta);
            checkAchievements(true, true, false);
            UserManager.getInstance().save();
            return true;
        }

        if (dealerBJ) {
            player.addLoss();
            state = GameState.ROUND_OVER;
            payoutAmount = 0;
            roundResult = "Dealer has Blackjack! Dealer Wins";
            int insDelta = resolveInsurance();
            recordHistory("LOSS", -currentBet + insDelta);
            checkAchievements(false, false, false);
            UserManager.getInstance().save();
            return true;
        }

        state = GameState.PLAYING;
        roundResult = "Your Turn";
        return true;
    }

    public boolean hasBlackjack() {
        return playerHand != null && playerHand.isBlackjack();
    }

    public void hit() {
        if (state != GameState.PLAYING) {
            return;
        }

        playerHand.addCard(deck.dealCard());

        if (playerHand.getValue() > 21) {
            player.addLoss();
            state = GameState.ROUND_OVER;
            payoutAmount = 0;
            roundResult = "BUST! Dealer Wins";
            int insDelta = resolveInsurance();
            recordHistory("BUST", -currentBet + insDelta);
            UserManager.getInstance().save();
        }
    }

    public String stand() {
        if (state != GameState.PLAYING && state != GameState.DEALER_TURN) {
            return roundResult;
        }

        state = GameState.DEALER_TURN;

        while (dealerHand.getValue() < 17) {
            dealerHand.addCard(deck.dealCard());
        }

        return finishRound();
    }

    /**
     * Executes one dealer draw step for animated dealer turns.
     * Returns true if dealer needs more cards, false if dealer turn is finished.
     */
    public boolean dealerStep() {
        if (state == GameState.PLAYING) {
            state = GameState.DEALER_TURN;
        }

        if (dealerHand.getValue() < 17) {
            dealerHand.addCard(deck.dealCard());
            if (dealerHand.getValue() < 17) {
                return true; // Still needs more cards
            }
        }

        finishRound();
        return false;
    }

    public String finishRound() {
        int playerScore = playerHand.getValue();
        int dealerScore = dealerHand.getValue();

        state = GameState.ROUND_OVER;
        int net = 0;

        if (playerScore > 21) {
            player.addLoss();
            payoutAmount = 0;
            roundResult = "BUST! Dealer Wins";
            net = -currentBet;
        } else if (dealerScore > 21) {
            int win = currentBet * 2;
            player.addTokens(win);
            player.addWin();
            payoutAmount = win;
            roundResult = "Dealer Busts! You Win (+$" + currentBet + ")";
            net = currentBet;
        } else if (playerScore > dealerScore) {
            int win = currentBet * 2;
            player.addTokens(win);
            player.addWin();
            payoutAmount = win;
            roundResult = "You Win! (+$" + currentBet + ")";
            net = currentBet;
        } else if (playerScore < dealerScore) {
            player.addLoss();
            payoutAmount = 0;
            roundResult = "Dealer Wins";
            net = -currentBet;
        } else {
            // Push
            player.addTokens(currentBet);
            player.addPush();
            payoutAmount = currentBet;
            roundResult = "Push (Draw)";
            net = 0;
        }

        int insDelta = resolveInsurance();
        String outcomeCode = roundResult.contains("Win") ? "WIN" : (roundResult.contains("Push") ? "PUSH" : "LOSS");
        recordHistory(outcomeCode, net + insDelta);

        boolean won = (dealerScore > 21 && playerScore <= 21) || (playerScore <= 21 && playerScore > dealerScore);
        checkAchievements(won, false, wasDoubleDown);

        UserManager.getInstance().save();
        return roundResult;
    }

    public List<Achievement> getNewlyUnlockedAchievements() {
        return Collections.unmodifiableList(new ArrayList<>(newlyUnlockedAchievements));
    }

    public void clearNewlyUnlockedAchievements() {
        newlyUnlockedAchievements.clear();
    }

    private void checkAchievements(boolean won, boolean isBlackjack, boolean isDoubleDown) {
        newlyUnlockedAchievements.clear();
        if (player == null) return;

        if (currentBet >= 500) {
            tryUnlock(Achievement.HIGH_ROLLER);
        }

        if (won) {
            tryUnlock(Achievement.FIRST_WIN);
            if (isBlackjack) {
                tryUnlock(Achievement.NATURAL_21);
            }
            if (isDoubleDown) {
                tryUnlock(Achievement.DOUBLE_DOWN_HERO);
            }
            if (playerHand != null && playerHand.getCards().size() >= 5 && playerHand.getValue() <= 21) {
                tryUnlock(Achievement.FIVE_CARD_CHARLIE);
            }
            if (player.getWinStreak() >= 3) {
                tryUnlock(Achievement.WIN_STREAK_3);
            }
            if (player.getWinStreak() >= 5) {
                tryUnlock(Achievement.WIN_STREAK_5);
            }
            if (player.getTokens() - payoutAmount < 50) {
                tryUnlock(Achievement.SURVIVOR);
            }
        }

        if (player.getTokens() >= 5000) {
            tryUnlock(Achievement.BANKROLL_5K);
        }
        if (player.getTokens() >= 10000) {
            tryUnlock(Achievement.BANKROLL_10K);
        }
    }

    private void tryUnlock(Achievement a) {
        if (player.unlockAchievement(a)) {
            newlyUnlockedAchievements.add(a);
        }
    }

    public void startNewRound() {
        currentBet = 0;
        insuranceBet = 0;
        playerHand = null;
        dealerHand = null;
        payoutAmount = 0;
        roundResult = "";
        state = GameState.BETTING;
    }

    public List<HandHistoryRecord> getHandHistory() {
        return Collections.unmodifiableList(handHistory);
    }

    public int getSessionProfit() {
        return sessionProfit;
    }

    public void rebuy(int amount) {
        player.rebuy(amount);
        UserManager.getInstance().save();
    }

    public boolean isPlayerBusted() {
        return playerHand != null && playerHand.getValue() > 21;
    }

    public boolean isRoundOver() {
        return state == GameState.ROUND_OVER;
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public int getCurrentBet() {
        return currentBet;
    }

    public int getLastBet() {
        return lastBet;
    }

    public int getPayoutAmount() {
        return payoutAmount;
    }

    public String getRoundResult() {
        return roundResult;
    }

    public Player getPlayer() {
        return player;
    }

    public Hand getPlayerHand() {
        return playerHand;
    }

    public Hand getDealerHand() {
        return dealerHand;
    }

    public Deck getDeck() {
        return deck;
    }

    public int getWins() {
        return player.getWins();
    }

    public int getLosses() {
        return player.getLosses();
    }

    public int getWinStreak() {
        return player.getWinStreak();
    }
}
