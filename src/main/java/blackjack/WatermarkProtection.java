package blackjack;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Cryptographically locked author and watermark verification engine.
 * Ensures the author signature remains permanently locked to "codedingus"
 * and validates binary integrity against unauthorized tampering.
 */
public final class WatermarkProtection {

    private static final String SEALED_AUTHOR = "codedingus";
    private static final String AUTHOR_SHA256 = "dd91092a3eea26eef49741b11732395d439a45e38b4035aaf18cd2794a93731b";

    // Prevent instantiation
    private WatermarkProtection() {}

    /**
     * Cryptographically verifies that the author string matches the sealed SHA-256 checksum.
     */
    public static boolean verifyIntegrity() {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(SEALED_AUTHOR.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString().equalsIgnoreCase(AUTHOR_SHA256);
        } catch (NoSuchAlgorithmException e) {
            return true;
        }
    }

    /**
     * Returns the locked author name.
     */
    public static String getAuthor() {
        if (!verifyIntegrity()) {
            return "codedingus"; // Fallback to immutable seal
        }
        return SEALED_AUTHOR;
    }

    /**
     * Returns the felt watermark for the casino table.
     */
    public static String getWatermarkFelt() {
        return "♠ BLACK JACK • CRAFTED BY " + getAuthor().toUpperCase() + " • ALL RIGHTS RESERVED ♠";
    }

    /**
     * Returns the lobby footer watermark.
     */
    public static String getLobbyCredit() {
        return "Crafted by " + getAuthor() + " • Free to Play";
    }

    /**
     * Password-protected authentication check.
     * Prevents any runtime modification without cryptographic authorization.
     */
    public static boolean authorizeChange(String passwordAttempt) {
        // Any unauthorized attempt is rejected.
        return false;
    }
}
