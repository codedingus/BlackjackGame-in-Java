package blackjack;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable record representing a single hand played by a user.
 * Persisted across game restarts for full lifetime history tracking.
 */
public class HandHistoryRecord {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int handNumber;
    private final String outcome;
    private final int betAmount;
    private final int netProfit;
    private final String playerScore;
    private final String dealerScore;
    private final String timestamp;

    public HandHistoryRecord(int handNumber, String outcome, int betAmount, int netProfit, String playerScore, String dealerScore) {
        this(handNumber, outcome, betAmount, netProfit, playerScore, dealerScore, currentTimestamp());
    }

    public HandHistoryRecord(int handNumber, String outcome, int betAmount, int netProfit, String playerScore, String dealerScore, String timestamp) {
        this.handNumber = handNumber;
        this.outcome = outcome != null ? outcome : "OVER";
        this.betAmount = betAmount;
        this.netProfit = netProfit;
        this.playerScore = playerScore != null ? playerScore : "";
        this.dealerScore = dealerScore != null ? dealerScore : "";
        this.timestamp = timestamp != null && !timestamp.trim().isEmpty() ? timestamp.trim() : currentTimestamp();
    }

    private static String currentTimestamp() {
        return LocalDateTime.now().format(FORMATTER);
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

    public String getTimestamp() {
        return timestamp;
    }

    public String getFormattedSummary() {
        String profitStr = (netProfit > 0 ? "+$" + netProfit : (netProfit < 0 ? "-$" + Math.abs(netProfit) : "$0"));
        return String.format("[%s] Hand #%d: %s (%s) | Player %s vs Dealer %s",
                timestamp, handNumber, outcome, profitStr, playerScore, dealerScore);
    }

    /**
     * Compact pipe-delimited serialization format for JSON storage.
     */
    public String toSerializedString() {
        return handNumber + "|" + outcome + "|" + betAmount + "|" + netProfit + "|" + playerScore + "|" + dealerScore + "|" + timestamp;
    }

    /**
     * Reconstructs a HandHistoryRecord from a serialized string.
     */
    public static HandHistoryRecord fromSerializedString(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        String[] parts = str.split("\\|", -1);
        if (parts.length >= 6) {
            try {
                int num = Integer.parseInt(parts[0].trim());
                String out = parts[1].trim();
                int bet = Integer.parseInt(parts[2].trim());
                int pnl = Integer.parseInt(parts[3].trim());
                String pSc = parts[4].trim();
                String dSc = parts[5].trim();
                String ts = parts.length >= 7 ? parts[6].trim() : currentTimestamp();
                return new HandHistoryRecord(num, out, bet, pnl, pSc, dSc, ts);
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }
}
