package blackjack;

public class StrategyAdvisor {

    public enum Recommendation {
        HIT("HIT", "Draw another card to improve your hand total"),
        STAND("STAND", "Keep current total and hold against dealer"),
        DOUBLE("DOUBLE", "Double bet for 1 card - strong mathematical edge"),
        SURRENDER("SURRENDER", "Surrender half bet against dealer strength");

        private final String action;
        private final String explanation;

        Recommendation(String action, String explanation) {
            this.action = action;
            this.explanation = explanation;
        }

        public String getAction() {
            return action;
        }

        public String getExplanation() {
            return explanation;
        }
    }

    public static class Advice {
        private final Recommendation recommendation;
        private final String reasoning;

        public Advice(Recommendation recommendation, String reasoning) {
            this.recommendation = recommendation;
            this.reasoning = reasoning;
        }

        public Recommendation getRecommendation() {
            return recommendation;
        }

        public String getReasoning() {
            return reasoning;
        }

        public String getFormattedHint() {
            return recommendation.getAction() + " (" + reasoning + ")";
        }
    }

    public static Advice getAdvice(Hand playerHand, Card dealerUpCard, boolean canDouble, boolean canSurrender) {
        if (playerHand == null || dealerUpCard == null || playerHand.getCards().isEmpty()) {
            return new Advice(Recommendation.STAND, "Waiting for cards");
        }

        int pVal = playerHand.getValue();
        if (pVal >= 21) {
            return new Advice(Recommendation.STAND, "Hand total is 21 or higher");
        }

        int dVal = dealerUpCard.getValue();
        boolean isSoft = playerHand.isSoft();
        int cardCount = playerHand.getCards().size();

        // 1. Surrender considerations (first 2 cards only)
        if (canSurrender && cardCount == 2 && !isSoft) {
            if (pVal == 16 && (dVal == 9 || dVal == 10 || dVal == 11)) {
                return new Advice(Recommendation.SURRENDER, "Hard 16 vs dealer " + dVal + " is high-risk");
            }
            if (pVal == 15 && dVal == 10) {
                return new Advice(Recommendation.SURRENDER, "Hard 15 vs dealer 10 is high-risk");
            }
        }

        // 2. Soft hands (contains usable Ace)
        if (isSoft) {
            switch (pVal) {
                case 20:
                    return new Advice(Recommendation.STAND, "Soft 20 is a dominant winning hand");
                case 19:
                    if (canDouble && dVal == 6) {
                        return new Advice(Recommendation.DOUBLE, "Double soft 19 vs dealer bust card 6");
                    }
                    return new Advice(Recommendation.STAND, "Soft 19 stands against dealer " + dVal);
                case 18:
                    if (canDouble && (dVal >= 2 && dVal <= 6)) {
                        return new Advice(Recommendation.DOUBLE, "Double soft 18 vs dealer weak upcard " + dVal);
                    }
                    if (dVal == 7 || dVal == 8) {
                        return new Advice(Recommendation.STAND, "Soft 18 stands vs dealer " + dVal);
                    }
                    return new Advice(Recommendation.HIT, "Soft 18 hits vs dealer strong upcard " + dVal);
                case 17:
                    if (canDouble && (dVal >= 3 && dVal <= 6)) {
                        return new Advice(Recommendation.DOUBLE, "Double soft 17 vs dealer " + dVal);
                    }
                    return new Advice(Recommendation.HIT, "Always hit soft 17 (cannot bust)");
                case 15:
                case 16:
                    if (canDouble && (dVal >= 4 && dVal <= 6)) {
                        return new Advice(Recommendation.DOUBLE, "Double soft " + pVal + " vs dealer " + dVal);
                    }
                    return new Advice(Recommendation.HIT, "Hit soft " + pVal + " to improve total");
                case 13:
                case 14:
                    if (canDouble && (dVal == 5 || dVal == 6)) {
                        return new Advice(Recommendation.DOUBLE, "Double soft " + pVal + " vs dealer bust card " + dVal);
                    }
                    return new Advice(Recommendation.HIT, "Hit soft " + pVal + " (safe hit)");
                default:
                    return new Advice(Recommendation.HIT, "Hit soft hand");
            }
        }

        // 3. Hard hands
        if (pVal >= 17) {
            return new Advice(Recommendation.STAND, "Hard " + pVal + " - always stand on 17+");
        }

        if (pVal >= 13 && pVal <= 16) {
            if (dVal >= 2 && dVal <= 6) {
                return new Advice(Recommendation.STAND, "Dealer upcard " + dVal + " is in the bust zone");
            } else {
                return new Advice(Recommendation.HIT, "Hit hard " + pVal + " vs dealer strong upcard " + dVal);
            }
        }

        if (pVal == 12) {
            if (dVal >= 4 && dVal <= 6) {
                return new Advice(Recommendation.STAND, "Dealer upcard " + dVal + " is weak; avoid busting on 12");
            } else {
                return new Advice(Recommendation.HIT, "Hit 12 vs dealer upcard " + dVal);
            }
        }

        if (pVal == 11) {
            if (canDouble && dVal <= 10) {
                return new Advice(Recommendation.DOUBLE, "Double 11 vs dealer " + dVal + " - maximum expectation");
            }
            return new Advice(Recommendation.HIT, "Hit 11 to reach 21");
        }

        if (pVal == 10) {
            if (canDouble && dVal >= 2 && dVal <= 9) {
                return new Advice(Recommendation.DOUBLE, "Double 10 vs dealer " + dVal);
            }
            return new Advice(Recommendation.HIT, "Hit 10 vs dealer strong upcard " + dVal);
        }

        if (pVal == 9) {
            if (canDouble && dVal >= 3 && dVal <= 6) {
                return new Advice(Recommendation.DOUBLE, "Double 9 vs dealer weak upcard " + dVal);
            }
            return new Advice(Recommendation.HIT, "Hit 9 to build a stronger total");
        }

        return new Advice(Recommendation.HIT, "Hit low total " + pVal + " safely");
    }
}

