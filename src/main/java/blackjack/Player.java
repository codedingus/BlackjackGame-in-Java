package blackjack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Player {

    private final String name;
    private int tokens;

    private int wins;
    private int losses;
    private int pushes;
    private int winStreak;
    private int highestWinStreak;

    private final Set<String> achievements = new LinkedHashSet<>();
    private final java.util.List<HandHistoryRecord> handHistory = new java.util.ArrayList<>();

    public Player(String name) {
        this(name, 1000, 0, 0, 0, 0, 0, null, null);
    }

    public Player(String name, int tokens, int wins, int losses, int pushes, int winStreak, int highestWinStreak) {
        this(name, tokens, wins, losses, pushes, winStreak, highestWinStreak, null, null);
    }

    public Player(String name, int tokens, int wins, int losses, int pushes, int winStreak, int highestWinStreak,
                  Collection<String> unlockedAchievements) {
        this(name, tokens, wins, losses, pushes, winStreak, highestWinStreak, unlockedAchievements, null);
    }

    public Player(String name, int tokens, int wins, int losses, int pushes, int winStreak, int highestWinStreak,
                  Collection<String> unlockedAchievements, Collection<HandHistoryRecord> history) {
        this.name = name != null && !name.trim().isEmpty() ? name.trim() : "Player";
        this.tokens = tokens >= 0 ? tokens : 1000;
        this.wins = Math.max(0, wins);
        this.losses = Math.max(0, losses);
        this.pushes = Math.max(0, pushes);
        this.winStreak = Math.max(0, winStreak);
        this.highestWinStreak = Math.max(0, highestWinStreak);
        if (unlockedAchievements != null) {
            for (String a : unlockedAchievements) {
                if (a != null && !a.trim().isEmpty()) {
                    this.achievements.add(a.trim().toUpperCase());
                }
            }
        }
        if (history != null) {
            for (HandHistoryRecord r : history) {
                if (r != null) {
                    this.handHistory.add(r);
                }
            }
        }
    }

    public String getName() {
        return name;
    }

    public int getTokens() {
        return tokens;
    }

    public void addTokens(int amount) {
        tokens += amount;
    }

    public boolean removeTokens(int amount) {
        if (amount > tokens) {
            return false;
        }
        tokens -= amount;
        return true;
    }

    public void addWin() {
        wins++;
        winStreak++;
        if (winStreak > highestWinStreak) {
            highestWinStreak = winStreak;
        }
    }

    public void addLoss() {
        losses++;
        winStreak = 0;
    }

    public void addPush() {
        pushes++;
    }

    public void rebuy(int amount) {
        if (amount > 0) {
            tokens += amount;
        }
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getPushes() {
        return pushes;
    }

    public int getWinStreak() {
        return winStreak;
    }

    public int getHighestWinStreak() {
        return highestWinStreak;
    }

    public int getTotalHands() {
        return wins + losses + pushes;
    }

    public double getWinRate() {
        int total = getTotalHands();
        if (total == 0) return 0.0;
        return (wins * 100.0) / total;
    }

    public boolean unlockAchievement(Achievement achievement) {
        if (achievement == null) return false;
        return unlockAchievement(achievement.getId());
    }

    public boolean unlockAchievement(String achievementId) {
        if (achievementId == null || achievementId.trim().isEmpty()) return false;
        return achievements.add(achievementId.trim().toUpperCase());
    }

    public boolean hasAchievement(Achievement achievement) {
        if (achievement == null) return false;
        return hasAchievement(achievement.getId());
    }

    public boolean hasAchievement(String achievementId) {
        if (achievementId == null) return false;
        return achievements.contains(achievementId.trim().toUpperCase());
    }

    public Set<String> getAchievements() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(achievements));
    }

    public int getAchievementCount() {
        return achievements.size();
    }

    public synchronized java.util.List<HandHistoryRecord> getHandHistory() {
        return Collections.unmodifiableList(new java.util.ArrayList<>(handHistory));
    }

    public synchronized void addHandHistory(HandHistoryRecord record) {
        if (record != null) {
            handHistory.add(record);
        }
    }

    public synchronized int getLifetimeNetProfit() {
        int net = 0;
        for (HandHistoryRecord r : handHistory) {
            net += r.getNetProfit();
        }
        return net;
    }
}
