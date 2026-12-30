package dev.got2bekidden.pvparena.data;

import java.util.Arrays;
import java.util.List;

public enum PvPTier {
    LT6("LT6", 1), HT6("HT6", 2),
    LT5("LT5", 3), HT5("HT5", 4),
    LT4("LT4", 5), HT4("HT4", 6),
    LT3("LT3", 7), HT3("HT3", 8),
    LT2("LT2", 9), HT2("HT2", 10),
    LT1("LT1", 11), HT1("HT1", 12);

    private final String displayName;
    private final int difficulty;
    PvPTier(String displayName, int difficulty) {
        this.displayName = displayName;
        this.difficulty = difficulty;
    }
    public String displayName() { return displayName; }
    public int difficulty() { return difficulty; }
    public static List<PvPTier> all() { return Arrays.asList(values()); }
}
