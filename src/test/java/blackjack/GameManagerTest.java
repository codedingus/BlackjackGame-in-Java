package blackjack;

public class GameManagerTest {

    public static void main(String[] args) {
        testHandCalculations();
        testPlayerStats();
        testDeckReshuffle();
        testGameManagerBetting();
        testGameManagerNaturalBlackjack();
        testGameManagerStandAndHit();
        testGameManagerDoubleDown();
        testGameManagerDoubleDownDeal();
        testGameManagerSurrender();
        testSoundManagerResilience();
        testCardPanelAndChipButton();
        testStrategyAdvisor();
        testTableThemes();
        testCardCounting();
        testInsuranceAndHistory();
        testAchievements();
        System.out.println("ALL LOGIC & COMPONENT TESTS PASSED SUCCESSFULLY!");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Test failed: " + message + " (Expected " + expected + ", got " + actual + ")");
        }
    }

    private static void testHandCalculations() {
        Hand hand = new Hand();
        hand.addCard(new Card("Hearts", "Ace", 11));
        hand.addCard(new Card("Spades", "King", 10));
        assertTrue(hand.isBlackjack(), "Ace + King should be Blackjack");
        assertEquals(21, hand.getValue(), "Ace + King value is 21");
        assertFalse(hand.isSoft(), "Blackjack is not soft 17");

        Hand softHand = new Hand();
        softHand.addCard(new Card("Hearts", "Ace", 11));
        softHand.addCard(new Card("Clubs", "6", 6));
        assertEquals(17, softHand.getValue(), "Ace + 6 is 17");
        assertTrue(softHand.isSoft(), "Ace + 6 is soft 17");

        softHand.addCard(new Card("Diamonds", "8", 8));
        assertEquals(15, softHand.getValue(), "Ace + 6 + 8 is 15 (Ace becomes 1)");
        assertFalse(softHand.isSoft(), "Hand is now hard 15");

        Hand multiAce = new Hand();
        multiAce.addCard(new Card("Hearts", "Ace", 11));
        multiAce.addCard(new Card("Diamonds", "Ace", 11));
        assertEquals(12, multiAce.getValue(), "Ace + Ace is 12");
        assertTrue(multiAce.isSoft(), "Ace + Ace is soft 12");

        multiAce.addCard(new Card("Clubs", "9", 9));
        assertEquals(21, multiAce.getValue(), "Ace + Ace + 9 is 21");
    }

    private static void testPlayerStats() {
        Player player = new Player("Tester");
        assertEquals(1000, player.getTokens(), "Initial tokens 1000");

        player.removeTokens(200);
        assertEquals(800, player.getTokens(), "Tokens after removing 200");

        player.addTokens(500);
        assertEquals(1300, player.getTokens(), "Tokens after adding 500");

        player.addWin();
        player.addWin();
        assertEquals(2, player.getWinStreak(), "Win streak 2");
        assertEquals(2, player.getHighestWinStreak(), "Highest streak 2");

        player.addLoss();
        assertEquals(0, player.getWinStreak(), "Streak reset to 0 on loss");
        assertEquals(2, player.getHighestWinStreak(), "Highest streak remembered");

        player.addPush();
        assertEquals(1, player.getPushes(), "Push recorded");
        assertEquals(4, player.getTotalHands(), "Total hands 4 (2 wins, 1 loss, 1 push)");
        assertEquals(50.0, player.getWinRate(), "Win rate 50%");

        player.rebuy(1000);
        assertEquals(2300, player.getTokens(), "Rebuy adds tokens");
    }

    private static void testDeckReshuffle() {
        Deck deck = new Deck(2); // 104 cards
        int initial = deck.getRemainingCards();
        assertEquals(104, initial, "Initial cards 104");

        // Deal cards and ensure never throws
        for (int i = 0; i < 200; i++) {
            Card c = deck.dealCard();
            assertTrue(c != null, "Dealt card must not be null");
        }
        assertTrue(deck.getRemainingCards() > 0, "Shoe auto reshuffles when low");
    }

    private static void testGameManagerBetting() {
        GameManager gm = new GameManager("Player");
        assertTrue(gm.addBet(100), "Can add bet 100");
        assertTrue(gm.addBet(50), "Can add bet 50");
        assertEquals(150, gm.getCurrentBet(), "Current bet 150");

        assertTrue(gm.doubleBet(), "Can double bet");
        assertEquals(300, gm.getCurrentBet(), "Current bet doubled to 300");

        gm.clearBet();
        assertEquals(0, gm.getCurrentBet(), "Cleared bet");

        gm.allIn();
        assertEquals(1000, gm.getCurrentBet(), "All in bet 1000");

        gm.clearBet();
        assertFalse(gm.addBet(1500), "Cannot bet more than tokens");
    }

    private static void testGameManagerNaturalBlackjack() {
        for (int round = 0; round < 50; round++) {
            GameManager gm = new GameManager("Player");
            gm.addBet(100);
            gm.dealCards();
            if (gm.hasBlackjack()) {
                assertTrue(gm.isRoundOver(), "Natural Blackjack must end round immediately");
                if (gm.getDealerHand().isBlackjack()) {
                    assertEquals(1000, gm.getPlayer().getTokens(), "Push on dual blackjack returns bet");
                } else {
                    assertEquals(1150, gm.getPlayer().getTokens(), "Blackjack 3:2 payout on $100 gives $150 profit");
                }
            }
        }
    }

    private static void testGameManagerStandAndHit() {
        GameManager gm = new GameManager("Player");
        gm.addBet(100);
        gm.dealCards();

        if (!gm.isRoundOver()) {
            assertEquals(GameState.PLAYING, gm.getState(), "State should be PLAYING");
            int initialCards = gm.getPlayerHand().getCards().size();
            assertEquals(2, initialCards, "Player has 2 cards initially");

            if (gm.getPlayerHand().getValue() < 12) {
                gm.hit();
                assertTrue(gm.getPlayerHand().getCards().size() >= 3, "Hit adds card");
            }

            if (!gm.isRoundOver()) {
                String result = gm.stand();
                assertTrue(gm.isRoundOver(), "Stand ends round");
                assertTrue(gm.getDealerHand().getValue() >= 17 || gm.getDealerHand().getValue() > 21,
                        "Dealer must stand on 17+ or bust");
            }
        }
    }

    private static void testGameManagerDoubleDown() {
        GameManager gm = new GameManager("Player");
        gm.addBet(100);
        gm.dealCards();

        if (gm.getState() == GameState.PLAYING) {
            boolean canDD = gm.canDoubleDown();
            assertTrue(canDD, "Can double down on initial 2 cards with enough tokens");

            gm.doubleDown();
            assertTrue(gm.isRoundOver(), "Double down ends round after 1 card");
            assertEquals(3, gm.getPlayerHand().getCards().size(), "Player received exactly 1 card on double down");
        }
    }

    private static void testGameManagerDoubleDownDeal() {
        GameManager gm = new GameManager("Player");
        gm.addBet(100);
        gm.dealCards();

        if (gm.getState() == GameState.PLAYING) {
            boolean survived = gm.doubleDownDeal();
            assertEquals(3, gm.getPlayerHand().getCards().size(), "Player got 3rd card on doubleDownDeal");
            if (survived) {
                assertEquals(GameState.PLAYING, gm.getState(), "Survived double down leaves state ready for stand");
            } else {
                assertTrue(gm.isRoundOver(), "Busted double down ends round");
            }
        }
    }

    private static void testGameManagerSurrender() {
        GameManager gm = new GameManager("Player");
        gm.addBet(100);
        gm.dealCards();

        if (gm.getState() == GameState.PLAYING) {
            assertTrue(gm.canSurrender(), "Can surrender on initial 2 cards");
            int tokensBefore = gm.getPlayer().getTokens();
            gm.surrender();
            assertTrue(gm.isRoundOver(), "Surrender ends round");
            assertEquals(tokensBefore + 50, gm.getPlayer().getTokens(), "Surrender refunds half bet");
        }
    }

    private static void testSoundManagerResilience() {
        SoundManager sm = SoundManager.getInstance();
        assertTrue(sm != null, "SoundManager singleton exists");
        // Verify audio calls never throw exceptions even in any environment
        sm.playChip();
        sm.playCardSlide();
        sm.playCardFlip();
        sm.playWin();
        sm.playBlackjack();
        sm.playBust();
        sm.playPush();
        sm.playClick();
        sm.setMuted(true);
        assertTrue(sm.isMuted(), "SoundManager muted");
        sm.playWin();
        sm.setMuted(false);
        assertFalse(sm.isMuted(), "SoundManager unmuted");
    }

    private static void testCardPanelAndChipButton() {
        Card card = new Card("Hearts", "Ace", 11);
        CardPanel panelFace = new CardPanel(card, false);
        CardPanel panelBack = new CardPanel(card, true);
        assertEquals(card, panelFace.getCard(), "CardPanel stores card");
        assertTrue(panelBack.isHidden(), "CardPanel hidden flag");

        ChipButton chip = new ChipButton("100", java.awt.Color.BLACK);
        assertEquals(100, chip.getAmount(), "ChipButton parses amount");
    }

    private static void testStrategyAdvisor() {
        // Hard 16 vs Dealer 10 with surrender enabled
        Hand h16 = new Hand();
        h16.addCard(new Card("Hearts", "10", 10));
        h16.addCard(new Card("Spades", "6", 6));
        Card d10 = new Card("Clubs", "10", 10);
        StrategyAdvisor.Advice a1 = StrategyAdvisor.getAdvice(h16, d10, true, true);
        assertEquals(StrategyAdvisor.Recommendation.SURRENDER, a1.getRecommendation(), "16 vs 10 surrenders");

        // Hard 16 vs Dealer 5 (bust zone)
        Card d5 = new Card("Diamonds", "5", 5);
        StrategyAdvisor.Advice a2 = StrategyAdvisor.getAdvice(h16, d5, true, true);
        assertEquals(StrategyAdvisor.Recommendation.STAND, a2.getRecommendation(), "16 vs 5 stands");

        // Hard 11 vs Dealer 6 with double
        Hand h11 = new Hand();
        h11.addCard(new Card("Hearts", "5", 5));
        h11.addCard(new Card("Clubs", "6", 6));
        StrategyAdvisor.Advice a3 = StrategyAdvisor.getAdvice(h11, d5, true, true);
        assertEquals(StrategyAdvisor.Recommendation.DOUBLE, a3.getRecommendation(), "11 vs 5 doubles");

        // Soft 18 (A,7) vs Dealer 9
        Hand s18 = new Hand();
        s18.addCard(new Card("Hearts", "Ace", 11));
        s18.addCard(new Card("Clubs", "7", 7));
        Card d9 = new Card("Spades", "9", 9);
        StrategyAdvisor.Advice a4 = StrategyAdvisor.getAdvice(s18, d9, true, true);
        assertEquals(StrategyAdvisor.Recommendation.HIT, a4.getRecommendation(), "Soft 18 vs 9 hits");

        // Soft 18 vs Dealer 5 with double
        StrategyAdvisor.Advice a5 = StrategyAdvisor.getAdvice(s18, d5, true, true);
        assertEquals(StrategyAdvisor.Recommendation.DOUBLE, a5.getRecommendation(), "Soft 18 vs 5 doubles");

        // Soft 20 vs Dealer 6
        Hand s20 = new Hand();
        s20.addCard(new Card("Hearts", "Ace", 11));
        s20.addCard(new Card("Clubs", "9", 9));
        StrategyAdvisor.Advice a6 = StrategyAdvisor.getAdvice(s20, d5, true, true);
        assertEquals(StrategyAdvisor.Recommendation.STAND, a6.getRecommendation(), "Soft 20 always stands");
    }

    private static void testTableThemes() {
        TableTheme t = TableTheme.EMERALD;
        assertEquals("Emerald Classic", t.getDisplayName(), "Emerald theme display name");

        TableTheme next1 = t.next();
        assertEquals(TableTheme.NAVY, next1, "Next after Emerald is Navy");

        TableTheme next2 = next1.next();
        assertEquals(TableTheme.CRIMSON, next2, "Next after Navy is Crimson");

        TableTheme next3 = next2.next();
        assertEquals(TableTheme.ONYX, next3, "Next after Crimson is Onyx");

        TableTheme next4 = next3.next();
        assertEquals(TableTheme.EMERALD, next4, "Cycle wraps back to Emerald");
    }

    private static void testCardCounting() {
        Deck deck = new Deck(6);
        assertEquals(0, deck.getRunningCount(), "Fresh deck count is 0");

        // Deal cards and verify count responds properly
        for (int i = 0; i < 52; i++) {
            deck.dealCard();
        }
        assertTrue(deck.getShoePercentDealt() > 0, "Shoe percent dealt increases");
        assertTrue(deck.getTrueCount() >= -20 && deck.getTrueCount() <= 20, "True count calculated within bounds");
    }

    private static void testInsuranceAndHistory() {
        GameManager gm = new GameManager("Tester");
        gm.addBet(100);
        gm.dealCards();

        if (gm.canTakeInsurance()) {
            boolean took = gm.takeInsurance();
            assertTrue(took, "Taking insurance succeeds when available");
            assertEquals(50, gm.getInsuranceBet(), "Insurance bet is half of current bet");
        }

        if (!gm.isRoundOver()) {
            gm.stand();
        }

        assertTrue(gm.isRoundOver(), "Round must be over");
        assertTrue(!gm.getHandHistory().isEmpty(), "Hand history recorded");
        HandHistoryRecord lastRecord = gm.getHandHistory().get(gm.getHandHistory().size() - 1);
        assertTrue(lastRecord.getFormattedSummary().contains("Hand #"), "Formatted summary contains Hand #");
    }

    private static void testAchievements() {
        Player p = new Player("AchieveTester");
        GameManager gm = new GameManager(p);

        // Test bet 500 triggers HIGH_ROLLER
        gm.addBet(500);
        gm.dealCards();
        if (!gm.isRoundOver()) {
            gm.stand();
        }

        assertTrue(p.hasAchievement(Achievement.HIGH_ROLLER), "Bet 500 unlocks HIGH_ROLLER");
        assertTrue(p.getAchievementCount() >= 1, "At least 1 achievement unlocked");

        // Test fromId
        assertEquals(Achievement.NATURAL_21, Achievement.fromId("NATURAL_21"), "fromId matches NATURAL_21");
        assertTrue(Achievement.fromId("INVALID") == null, "Invalid id returns null");
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }
}

