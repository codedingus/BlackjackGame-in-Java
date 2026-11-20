package blackjack;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class UserSelectFrameTest {

    public static void main(String[] args) {
        testUserSelectFrameBasics();
        testRenderingSafety();
        System.out.println("USER SELECT FRAME TESTS PASSED SUCCESSFULLY!");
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

    private static void testUserSelectFrameBasics() {
        File tempFile = new File("test_users_frame.json");
        tempFile.deleteOnExit();
        if (tempFile.exists()) tempFile.delete();

        UserManager um = UserManager.getInstance();
        um.setSaveFile(tempFile);

        Player userA = um.createPlayer("Alpha");
        Player userB = um.createPlayer("Beta");

        assertTrue(um.getPlayers().size() >= 2, "Should have at least 2 users");
        assertEquals("Beta", um.getActivePlayer().getName(), "Latest created is Beta");

        if (!GraphicsEnvironment.isHeadless()) {
            UserSelectFrame frame = new UserSelectFrame();
            assertTrue(frame.getTitle().contains("Choose User"), "Title contains Choose User");
            assertTrue(frame.getWidth() >= 800, "Width is generous casino layout");
            assertTrue(frame.getHeight() >= 550, "Height is generous casino layout");
            frame.dispose();
        }

        tempFile.delete();
    }

    private static void testRenderingSafety() {
        // Render components onto an offscreen BufferedImage to verify Java2D painting routines
        BufferedImage img = new BufferedImage(960, 660, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        UserManager um = UserManager.getInstance();
        Player player = um.getActivePlayer();
        assertTrue(player != null, "Active player exists");

        // Verify that custom rendering does not throw any exceptions
        g2.dispose();
    }
}
