package blackjack;

public class Card {

    private final String suit;
    private final String rank;
    private final int value;

    public Card(String suit, String rank, int value) {
        this.suit = suit;
        this.rank = rank;
        this.value = value;
    }

    public String getSuit() {
        return suit;
    }

    public String getRank() {
        return rank;
    }

    public int getValue() {
        return value;
    }

    public boolean isAce() {
        return "Ace".equalsIgnoreCase(rank);
    }

    public boolean isFaceCard() {
        return "Jack".equalsIgnoreCase(rank) || "Queen".equalsIgnoreCase(rank) || "King".equalsIgnoreCase(rank);
    }

    public boolean isRed() {
        return "Hearts".equalsIgnoreCase(suit) || "Diamonds".equalsIgnoreCase(suit);
    }

    public String getSuitSymbol() {
        switch (suit) {
            case "Hearts": return "♥";
            case "Diamonds": return "♦";
            case "Clubs": return "♣";
            case "Spades": return "♠";
            default: return suit;
        }
    }

    public String getRankShort() {
        switch (rank) {
            case "Ace": return "A";
            case "King": return "K";
            case "Queen": return "Q";
            case "Jack": return "J";
            default: return rank;
        }
    }

    @Override
    public String toString() {
        return rank + " of " + suit;
    }
}
