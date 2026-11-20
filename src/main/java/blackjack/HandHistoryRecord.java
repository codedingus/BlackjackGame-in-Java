package blackjack;

public class HandHistoryRecord {

    private final int handNumber;
    private final String outcome;
    private final int betAmount;
    private final int netProfit;
    private final String playerScore;
    private final String dealerScore;

    public HandHistoryRecord(int handNumber, String outcome, int betAmount, int netProfit, String playerScore, String dealerScore) {
        this.handNumber = handNumber;
        this.outcome = outcome != null ? outcome : "OVER";
        this.betAmount = betAmount;
        this.netProfit = netProfit;
        this.playerScore = playerScore != null ? playerScore : "";
        this.dealerScore = dealerScore != null ? dealerScore : "";
    }

    public int getHandNumber() {
        return handNumber;
    }

    public String getOutcome() {
        return outcome;
    }

    public int getBetAmount() {
        return betAmount;
    }

    public int getNetProfit() {
        return netProfit;
    }

    public String getPlayerScore() {
        return playerScore;
    }

    public String getDealerScore() {
        return dealerScore;
    }

    public String getFormattedSummary() {
        String profitStr = (netProfit > 0 ? "+$" + netProfit : (netProfit < 0 ? "-$" + Math.abs(netProfit) : "$0"));
        return String.format("Hand #%d: %s (%s) | Player %s vs Dealer %s",
                handNumber, outcome, profitStr, playerScore, dealerScore);
    }
}

