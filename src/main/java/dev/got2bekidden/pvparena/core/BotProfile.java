package dev.got2bekidden.pvparena.core;

import dev.got2bekidden.pvparena.data.PvPTier;
import java.util.Objects;

/** Saved opponent configuration. Difficulty is intentionally tunable per opponent. */
public record BotProfile(String id, String displayName, String skinOwner, PvPTier tier,
                         Style style, double aggression, double reactionSeconds,
                         double aimErrorDegrees, boolean adaptive) {
    public enum Style { BALANCED, AGGRESSIVE, DEFENSIVE, COMBO, EVASIVE, CRYSTAL }

    public BotProfile {
        Objects.requireNonNull(id);
        Objects.requireNonNull(displayName);
        Objects.requireNonNull(tier);
        Objects.requireNonNull(style);
        aggression = clamp(aggression, 0.0, 1.0);
        reactionSeconds = clamp(reactionSeconds, 0.0, 2.0);
        aimErrorDegrees = clamp(aimErrorDegrees, 0.0, 90.0);
    }

    public static BotProfile preset(String name, PvPTier tier, Style style) {
        double rank = (tier.difficulty() - 1) / 11.0;
        return new BotProfile(name.toLowerCase().replaceAll("[^a-z0-9_-]", "_"),
                name, null, tier, style, 0.25 + rank * 0.7,
                0.65 - rank * 0.5, 18.0 - rank * 15.0, true);
    }

    public BotProfile withAdaptation(double playerWinRate) {
        if (!adaptive) return this;
        double pressure = clamp(playerWinRate, 0.0, 1.0);
        return new BotProfile(id, displayName, skinOwner, tier, style,
                aggression + (pressure - 0.5) * 0.16,
                reactionSeconds - (pressure - 0.5) * 0.12,
                aimErrorDegrees - (pressure - 0.5) * 3.0, true);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
