package blackjack;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserManager {

    private static UserManager instance;

    private final List<Player> players = new ArrayList<>();
    private Player activePlayer;
    private File saveFile = new File("user_profiles.json");

    private UserManager() {
        load();
    }

    public static synchronized UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public synchronized void setSaveFile(File file) {
        if (file != null) {
            this.saveFile = file;
            load();
        }
    }

    public synchronized List<Player> getPlayers() {
        return Collections.unmodifiableList(new ArrayList<>(players));
    }

    public synchronized Player getActivePlayer() {
        if (activePlayer == null) {
            if (players.isEmpty()) {
                Player defaultPlayer = new Player("Player");
                players.add(defaultPlayer);
                activePlayer = defaultPlayer;
                save();
            } else {
                activePlayer = players.get(0);
            }
        }
        return activePlayer;
    }

    public synchronized boolean setActivePlayer(String name) {
        if (name == null) return false;
        for (Player p : players) {
            if (p.getName().equalsIgnoreCase(name.trim())) {
                activePlayer = p;
                save();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean playerExists(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        String cleanName = name.trim();
        for (Player p : players) {
            if (p.getName().equalsIgnoreCase(cleanName)) {
                return true;
            }
        }
        return false;
    }

    public synchronized Player createPlayer(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        String cleanName = name.trim();
        if (playerExists(cleanName)) {
            return null; // Duplicate name
        }

        Player newPlayer = new Player(cleanName);
        players.add(newPlayer);
        activePlayer = newPlayer;
        save();
        return newPlayer;
    }

    public synchronized boolean deletePlayer(String name) {
        if (name == null || players.size() <= 1) {
            return false; // Cannot delete the last user
        }

        Player toRemove = null;
        for (Player p : players) {
            if (p.getName().equalsIgnoreCase(name.trim())) {
                toRemove = p;
                break;
            }
        }

        if (toRemove != null) {
            players.remove(toRemove);
            if (activePlayer == toRemove) {
                activePlayer = players.get(0);
            }
            save();
            return true;
        }
        return false;
    }

    public synchronized boolean resetPlayer(String name) {
        if (name == null) return false;
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            if (p.getName().equalsIgnoreCase(name.trim())) {
                Player reset = new Player(p.getName(), 1000, 0, 0, 0, 0, 0);
                players.set(i, reset);
                if (activePlayer == p) {
                    activePlayer = reset;
                }
                save();
                return true;
            }
        }
        return false;
    }

    public synchronized void save() {
        if (saveFile == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        String currentActive = activePlayer != null ? activePlayer.getName() : "Player";
        sb.append("  \"activeUser\": \"").append(escapeJson(currentActive)).append("\",\n");
        sb.append("  \"users\": [\n");

        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            sb.append("    {\n");
            sb.append("      \"name\": \"").append(escapeJson(p.getName())).append("\",\n");
            sb.append("      \"tokens\": ").append(p.getTokens()).append(",\n");
            sb.append("      \"wins\": ").append(p.getWins()).append(",\n");
            sb.append("      \"losses\": ").append(p.getLosses()).append(",\n");
            sb.append("      \"pushes\": ").append(p.getPushes()).append(",\n");
            sb.append("      \"winStreak\": ").append(p.getWinStreak()).append(",\n");
            sb.append("      \"highestWinStreak\": ").append(p.getHighestWinStreak()).append(",\n");
            sb.append("      \"achievements\": [");
            int aIdx = 0;
            for (String a : p.getAchievements()) {
                if (aIdx > 0) sb.append(", ");
                sb.append("\"").append(escapeJson(a)).append("\"");
                aIdx++;
            }
            sb.append("],\n");
            sb.append("      \"history\": [");
            int hIdx = 0;
            for (HandHistoryRecord r : p.getHandHistory()) {
                if (hIdx > 0) sb.append(", ");
                sb.append("\"").append(escapeJson(r.toSerializedString())).append("\"");
                hIdx++;
            }
            sb.append("]\n");
            sb.append("    }");
            if (i < players.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }

        sb.append("  ]\n");
        sb.append("}\n");

        File tempFile = new File(saveFile.getAbsolutePath() + ".tmp");
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(tempFile), StandardCharsets.UTF_8))) {
            writer.write(sb.toString());
            writer.flush();
        } catch (IOException e) {
            return;
        }

        if (tempFile.exists()) {
            if (saveFile.exists()) {
                saveFile.delete();
            }
            tempFile.renameTo(saveFile);
        }
    }

    public synchronized void load() {
        players.clear();
        activePlayer = null;

        if (saveFile == null || !saveFile.exists() || saveFile.length() == 0) {
            createDefaultProfile();
            return;
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(saveFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            createDefaultProfile();
            return;
        }

        String json = content.toString();
        String loadedActiveUser = extractString(json, "activeUser");

        // Parse users array: find every {...} block inside users
        Pattern objPattern = Pattern.compile("\\{([^{}]+)\\}");
        Matcher objMatcher = objPattern.matcher(json);

        while (objMatcher.find()) {
            String block = objMatcher.group(1);
            String name = extractString(block, "name");
            if (name == null || name.trim().isEmpty()) {
                continue;
            }

            int tokens = extractInt(block, "tokens", 1000);
            int wins = extractInt(block, "wins", 0);
            int losses = extractInt(block, "losses", 0);
            int pushes = extractInt(block, "pushes", 0);
            int winStreak = extractInt(block, "winStreak", 0);
            int highestWinStreak = extractInt(block, "highestWinStreak", 0);

            List<String> unlocked = new ArrayList<>();
            int achIdx = block.indexOf("\"achievements\"");
            if (achIdx != -1) {
                String sub = block.substring(achIdx);
                int closeBracket = sub.indexOf("]");
                if (closeBracket != -1) {
                    Pattern achPattern = Pattern.compile("\"([A-Za-z0-9_]+)\"");
                    Matcher m = achPattern.matcher(sub.substring(0, closeBracket));
                    while (m.find()) {
                        String match = m.group(1);
                        if (!match.equalsIgnoreCase("achievements")) {
                            unlocked.add(match);
                        }
                    }
                }
            }

            List<HandHistoryRecord> historyList = new ArrayList<>();
            int histIdx = block.indexOf("\"history\"");
            if (histIdx != -1) {
                String sub = block.substring(histIdx);
                int closeBracket = sub.indexOf("]");
                if (closeBracket != -1) {
                    Pattern histPattern = Pattern.compile("\"([^\"]+)\"");
                    Matcher m = histPattern.matcher(sub.substring(0, closeBracket));
                    while (m.find()) {
                        String match = m.group(1);
                        if (!match.equalsIgnoreCase("history")) {
                            HandHistoryRecord rec = HandHistoryRecord.fromSerializedString(match.replace("\\\"", "\"").replace("\\\\", "\\"));
                            if (rec != null) {
                                historyList.add(rec);
                            }
                        }
                    }
                }
            }

            Player p = new Player(name, tokens, wins, losses, pushes, winStreak, highestWinStreak, unlocked, historyList);
            players.add(p);
        }

        if (players.isEmpty()) {
            createDefaultProfile();
            return;
        }

        // Set active user
        if (loadedActiveUser != null) {
            for (Player p : players) {
                if (p.getName().equalsIgnoreCase(loadedActiveUser)) {
                    activePlayer = p;
                    break;
                }
            }
        }
        if (activePlayer == null) {
            activePlayer = players.get(0);
        }
    }

    private void createDefaultProfile() {
        players.clear();
        Player def = new Player("Player");
        players.add(def);
        activePlayer = def;
        save();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String extractString(String block, String key) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher m = pattern.matcher(block);
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return null;
    }

    private int extractInt(String block, String key, int defaultVal) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)");
        Matcher m = pattern.matcher(block);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException ignored) {}
        }
        return defaultVal;
    }
}

