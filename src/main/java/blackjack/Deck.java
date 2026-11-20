package blackjack;

import java.util.ArrayList;
import java.util.Collections;

public class Deck {

    private final ArrayList<Card> cards;
    private final int numDecks;
    private final int shuffleThreshold;
    private boolean justReshuffled;
    private int runningCount;

    public Deck() {
        this(6); // Standard casino 6-deck shoe
    }

    public Deck(int numDecks) {
        this.numDecks = Math.max(1, numDecks);
        this.cards = new ArrayList<>();
        this.shuffleThreshold = (int) (this.numDecks * 52 * 0.25); // Reshuffle at 25% remaining
        this.justReshuffled = false;
        this.runningCount = 0;
        resetShoe();
    }

    public final void resetShoe() {
        cards.clear();
        runningCount = 0;

        String[] suits = {
                "Hearts",
                "Diamonds",
                "Clubs",
                "Spades"
        };

        String[] ranks = {
                "2", "3", "4", "5", "6", "7", "8", "9", "10",
                "Jack", "Queen", "King", "Ace"
        };

        int[] values = {
                2, 3, 4, 5, 6, 7, 8, 9, 10,
                10, 10, 10, 11
        };

        for (int d = 0; d < numDecks; d++) {
            for (String suit : suits) {
                for (int i = 0; i < ranks.length; i++) {
                    cards.add(new Card(suit, ranks[i], values[i]));
                }
            }
        }

        Collections.shuffle(cards);
        justReshuffled = true;
    }

    public Card dealCard() {
        if (cards.size() <= shuffleThreshold) {
            resetShoe();
        } else {
            justReshuffled = false;
        }

        if (cards.isEmpty()) {
            resetShoe();
        }

        Card dealt = cards.remove(0);

        // Hi-Lo card counting updates
        int v = dealt.getValue();
        if (v >= 2 && v <= 6) {
            runningCount++;
        } else if (v == 10 || dealt.isAce()) {
            runningCount--;
        }

        return dealt;
    }

    public int getRemainingCards() {
        return cards.size();
    }

    public int getTotalCards() {
        return numDecks * 52;
    }

    public int getRunningCount() {
        return runningCount;
    }

    public double getTrueCount() {
        double decksRemaining = Math.max(0.5, (double) cards.size() / 52.0);
        return (double) runningCount / decksRemaining;
    }

    public int getShoePercentDealt() {
        int total = getTotalCards();
        if (total <= 0) return 0;
        return (int) Math.round((1.0 - ((double) cards.size() / total)) * 100);
    }

    public boolean wasReshuffled() {
        return justReshuffled;
    }

    public void clearReshuffledFlag() {
        justReshuffled = false;
    }
}
