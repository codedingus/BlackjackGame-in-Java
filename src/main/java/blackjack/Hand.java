package blackjack;

import java.util.ArrayList;

public class Hand {

    private final ArrayList<Card> cards;

    public Hand() {
        cards = new ArrayList<>();
    }

    public void addCard(Card card) {
        if (card != null) {
            cards.add(card);
        }
    }

    public void clear() {
        cards.clear();
    }

    public ArrayList<Card> getCards() {
        return cards;
    }

    public int getValue() {
        int total = 0;
        int aces = 0;

        for (Card card : cards) {
            total += card.getValue();
            if ("Ace".equalsIgnoreCase(card.getRank())) {
                aces++;
            }
        }

        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }

        return total;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && getValue() == 21;
    }

    public boolean isBusted() {
        return getValue() > 21;
    }

    public boolean isSoft() {
        if (isBusted() || isBlackjack()) return false;
        int hardTotal = 0;
        int aceCount = 0;
        for (Card card : cards) {
            if ("Ace".equalsIgnoreCase(card.getRank())) {
                hardTotal += 1;
                aceCount++;
            } else {
                hardTotal += card.getValue();
            }
        }
        return aceCount > 0 && (hardTotal + 10) == getValue();
    }

    public String getDisplayScore() {
        if (cards.isEmpty()) {
            return "0";
        }
        int val = getValue();
        if (val > 21) {
            return "Bust (" + val + ")";
        }
        if (isBlackjack()) {
            return "Blackjack! (21)";
        }
        if (isSoft() && val < 21) {
            return "Soft " + val;
        }
        return String.valueOf(val);
    }
}