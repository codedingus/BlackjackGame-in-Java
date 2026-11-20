package blackjack;

import java.io.File;

public class UserManagerTest {

    public static void main(String[] args) {
        testUserCreationAndDuplicateHandling();
        testActiveUserSwitching();
        testPersistenceAndReload();
        testUserReset();
        testUserDeletionRules();
        testGameManagerUserIntegration();
        testUserSelectWorkflow();
        System.out.println("ALL USER SYSTEM TESTS PASSED SUCCESSFULLY!");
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

    private static void testUserCreationAndDuplicateHandling() {
        File tempFile = new File("test_users_1.json");
        tempFile.deleteOnExit();
        if (tempFile.exists()) tempFile.delete();

        UserManager um = UserManager.getInstance();
        um.setSaveFile(tempFile);

        assertEquals("Player", um.getActivePlayer().getName(), "Default player is 'Player'");

        Player alice = um.createPlayer("Alice");
        assertTrue(alice != null, "Alice should be created");
        assertEquals("Alice", alice.getName(), "Name is Alice");
        assertEquals(1000, alice.getTokens(), "Initial chips 1000");
        assertEquals("Alice", um.getActivePlayer().getName(), "Newly created user is active");

        Player dup = um.createPlayer("alice");
        assertTrue(dup == null, "Case-insensitive duplicate 'alice' should be rejected");

        Player dup2 = um.createPlayer("  Alice  ");
        assertTrue(dup2 == null, "Whitespace-padded duplicate should be rejected");

        Player empty = um.createPlayer("   ");
        assertTrue(empty == null, "Blank name should be rejected");

        tempFile.delete();
    }

    private static void testActiveUserSwitching() {
        File tempFile = new File("test_users_2.json");
        tempFile.deleteOnExit();
        if (tempFile.exists()) tempFile.delete();

        UserManager um = UserManager.getInstance();
        um.setSaveFile(tempFile);

        um.createPlayer("Bob");
        um.createPlayer("Charlie");

        assertEquals("Charlie", um.getActivePlayer().getName(), "Charlie is active");

        boolean switched = um.setActivePlayer("Bob");
        assertTrue(switched, "Switch to Bob succeeds");
        assertEquals("Bob", um.getActivePlayer().getName(), "Bob is now active");

        boolean switchedNonexistent = um.setActivePlayer("Nonexistent");
        assertTrue(!switchedNonexistent, "Switch to nonexistent fails");
        assertEquals("Bob", um.getActivePlayer().getName(), "Bob remains active");

        tempFile.delete();
    }

    private static void testPersistenceAndReload() {
        File tempFile = new File("test_users_3.json");
        tempFile.deleteOnExit();
        if (tempFile.exists()) tempFile.delete();

        UserManager um = UserManager.getInstance();
        um.setSaveFile(tempFile);

        Player dave = um.createPlayer("Dave");
        dave.addTokens(1500);
        dave.addWin();
        dave.addWin();
        dave.addPush();
        dave.unlockAchievement(Achievement.NATURAL_21);
        um.save();

        // Create new instance pointing to same file
        um.load();

        Player reloadedDave = um.getActivePlayer();
        assertEquals("Dave", reloadedDave.getName(), "Dave reloaded as active");
        assertEquals(2500, reloadedDave.getTokens(), "Dave tokens persisted (2500)");
        assertEquals(2, reloadedDave.getWins(), "Dave wins persisted (2)");
        assertEquals(1, reloadedDave.getPushes(), "Dave pushes persisted (1)");
        assertEquals(2, reloadedDave.getWinStreak(), "Dave streak persisted (2)");
        assertTrue(reloadedDave.hasAchievement(Achievement.NATURAL_21), "Dave achievement persisted");
        assertEquals(1, reloadedDave.getAchievementCount(), "Dave achievement count is 1");

        tempFile.delete();
    }

    private static void testUserReset() {
        File tempFile = new File("test_users_4.json");
        tempFile.deleteOnExit();
        if (tempFile.exists()) tempFile.delete();

        UserManager um = UserManager.getInstance();
        um.setSaveFile(tempFile);

        Player eve = um.createPlayer("Eve");
        eve.addTokens(500);
        eve.addWin();
        um.save();

        assertEquals(1500, eve.getTokens(), "Eve has 1500 tokens");
        assertEquals(1, eve.getWins(), "Eve has 1 win");

        boolean reset = um.resetPlayer("Eve");
        assertTrue(reset, "Reset Eve succeeds");

        Player resetEve = um.getActivePlayer();
        assertEquals(1000, resetEve.getTokens(), "Eve tokens reset to 1000");
        assertEquals(0, resetEve.getWins(), "Eve wins reset to 0");
        assertEquals(0, resetEve.getWinStreak(), "Eve streak reset to 0");

        tempFile.delete();
    }

    private static void testUserDeletionRules() {
        File tempFile = new File("test_users_5.json");
        tempFile.deleteOnExit();
        if (tempFile.exists()) tempFile.delete();

        UserManager um = UserManager.getInstance();
        um.setSaveFile(tempFile);

        // Initially only 1 user exists ("Player")
        assertEquals(1, um.getPlayers().size(), "1 player initially");
        boolean deletedSole = um.deletePlayer("Player");
        assertTrue(!deletedSole, "Cannot delete the sole user");

        um.createPlayer("Frank");
        assertEquals(2, um.getPlayers().size(), "2 players now");

        boolean deletedFrank = um.deletePlayer("Frank");
        assertTrue(deletedFrank, "Can delete Frank when 2 players exist");
        assertEquals(1, um.getPlayers().size(), "Back to 1 player");
        assertEquals("Player", um.getActivePlayer().getName(), "Active user switched back to Player");

        tempFile.delete();
    }

    private static void testGameManagerUserIntegration() {
        File tempFile = new File("test_users_6.json");
        tempFile.deleteOnExit();
        if (tempFile.exists()) tempFile.delete();

        UserManager um = UserManager.getInstance();
        um.setSaveFile(tempFile);

        Player userA = um.createPlayer("UserA");
        GameManager gm = new GameManager(userA);

        assertEquals("UserA", gm.getPlayer().getName(), "GameManager uses UserA");
        assertEquals(1000, gm.getPlayer().getTokens(), "UserA has 1000 tokens");

        Player userB = um.createPlayer("UserB");
        userB.addTokens(2000);
        um.save();

        gm.setPlayer(userB);
        assertEquals("UserB", gm.getPlayer().getName(), "GameManager switched to UserB");
        assertEquals(3000, gm.getPlayer().getTokens(), "UserB balance is 3000");

        tempFile.delete();
    }

    private static void testUserSelectWorkflow() {
        UserManager um = UserManager.getInstance();
        Player active = um.getActivePlayer();
        assertTrue(active != null, "Active player is never null for UserSelectFrame");
        assertTrue(!um.getPlayers().isEmpty(), "User list is never empty");

        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            UserSelectFrame frame = new UserSelectFrame();
            assertTrue(frame.getTitle().contains("Choose User"), "Title indicates choose user");
            frame.dispose();
        }
    }
}

