package dev.got2bekidden.pvparena.core;

/** Elo rating helper with a configurable K-factor. */
public record RankedRating(int rating, int wins, int losses, int streak, int bestStreak) {
    public RankedRating { if (rating < 0 || wins < 0 || losses < 0) throw new IllegalArgumentException(); }

    public RankedRating recordMatch(int opponentRating, boolean won) {
        double expected = 1.0 / (1.0 + Math.pow(10.0, (opponentRating - rating) / 400.0));
        int delta = (int) Math.round(32.0 * ((won ? 1.0 : 0.0) - expected));
        int nextStreak = won ? streak + 1 : 0;
        return new RankedRating(Math.max(0, rating + delta), wins + (won ? 1 : 0),
                losses + (won ? 0 : 1), nextStreak, Math.max(bestStreak, nextStreak));
    }

    public String division() {
        if (rating >= 2000) return "Master";
        if (rating >= 1800) return "Diamond";
        if (rating >= 1600) return "Platinum";
        if (rating >= 1400) return "Gold";
        if (rating >= 1200) return "Silver";
        return "Bronze";
    }
}
