package blackjack;

import java.awt.Color;

public enum TableTheme {
    EMERALD(
            "Emerald Classic",
            new Color[]{ new Color(16, 120, 62), new Color(10, 80, 42), new Color(5, 45, 24) },
            new Color(42, 20, 10),       // Mahogany
            new Color(212, 175, 55),     // Gold Trim
            new Color(212, 175, 55, 85), // Felt Arc
            new Color(235, 205, 110)     // Felt Text
    ),
    NAVY(
            "Monaco Navy",
            new Color[]{ new Color(20, 65, 135), new Color(12, 42, 95), new Color(6, 22, 54) },
            new Color(22, 24, 32),       // Dark Walnut
            new Color(215, 225, 245),    // Platinum Trim
            new Color(180, 210, 255, 85),// Felt Arc
            new Color(220, 235, 255)     // Felt Text
    ),
    CRIMSON(
            "Macau Crimson",
            new Color[]{ new Color(138, 25, 36), new Color(92, 15, 23), new Color(48, 8, 12) },
            new Color(36, 14, 18),       // Rosewood
            new Color(225, 185, 65),     // Gold Trim
            new Color(225, 185, 65, 85), // Felt Arc
            new Color(245, 215, 120)     // Felt Text
    ),
    ONYX(
            "Midnight VIP",
            new Color[]{ new Color(48, 52, 60), new Color(28, 32, 38), new Color(14, 16, 20) },
            new Color(18, 18, 20),       // Obsidian
            new Color(195, 160, 100),    // Bronze Trim
            new Color(195, 160, 100, 75),// Felt Arc
            new Color(225, 205, 170)     // Felt Text
    );

    private final String displayName;
    private final Color[] feltColors;
    private final Color railWood;
    private final Color railTrim;
    private final Color feltArc;
    private final Color feltText;

    TableTheme(String displayName, Color[] feltColors, Color railWood, Color railTrim, Color feltArc, Color feltText) {
        this.displayName = displayName;
        this.feltColors = feltColors;
        this.railWood = railWood;
        this.railTrim = railTrim;
        this.feltArc = feltArc;
        this.feltText = feltText;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Color[] getFeltColors() {
        return feltColors;
    }

    public Color getRailWood() {
        return railWood;
    }

    public Color getRailTrim() {
        return railTrim;
    }

    public Color getFeltArc() {
        return feltArc;
    }

    public Color getFeltText() {
        return feltText;
    }

    public TableTheme next() {
        TableTheme[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}

