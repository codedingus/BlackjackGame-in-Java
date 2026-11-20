package blackjack;

public enum Achievement {
    FIRST_WIN("FIRST_WIN", "First Victory", "Win your first hand at the table.", "BRONZE"),
    NATURAL_21("NATURAL_21", "Natural 21", "Hit a natural Blackjack on initial deal.", "SILVER"),
    DOUBLE_DOWN_HERO("DOUBLE_DOWN_HERO", "High Stakes", "Double down and win the hand.", "SILVER"),
    FIVE_CARD_CHARLIE("FIVE_CARD_CHARLIE", "Five-Card Charlie", "Draw 5 cards without busting.", "GOLD"),
    HIGH_ROLLER("HIGH_ROLLER", "High Roller", "Place a single bet of $500 or more.", "GOLD"),
    WIN_STREAK_3("WIN_STREAK_3", "Hot Streak", "Win 3 consecutive hands in a row.", "SILVER"),
    WIN_STREAK_5("WIN_STREAK_5", "Unstoppable", "Win 5 consecutive hands in a row.", "GOLD"),
    BANKROLL_5K("BANKROLL_5K", "High Society", "Grow your bankroll to $5,000 chips.", "GOLD"),
    BANKROLL_10K("BANKROLL_10K", "Whale Status", "Grow your bankroll to $10,000 chips.", "PLATINUM"),
    SURVIVOR("SURVIVOR", "The Comeback", "Win a hand after having less than $50 chips.", "PLATINUM");

    private final String id;
    private final String title;
    private final String description;
    private final String tier;

    Achievement(String id, String title, String description, String tier) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tier = tier;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTier() {
        return tier;
    }

    public static Achievement fromId(String id) {
        if (id == null) return null;
        for (Achievement a : values()) {
            if (a.id.equalsIgnoreCase(id.trim())) {
                return a;
            }
        }
        return null;
    }
}

