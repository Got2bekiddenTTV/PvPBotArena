package dev.got2bekidden.pvparena.core;

import java.util.Objects;

/**
 * Deterministic combat decision layer. The Minecraft adapter is responsible for
 * translating decisions into navigation, look, use-item, and attack calls.
 */
public final class CombatBrain {
    public enum Action { APPROACH, STRAFE_LEFT, STRAFE_RIGHT, RETREAT, BLOCK, HEAL, ATTACK, RESET_SPRINT, WAIT }

    public record Observation(double distance, double ownHealth, double maxHealth,
                              double targetHealth, boolean attackReady, boolean holdingShield,
                              boolean healingAvailable, boolean underProjectilePressure,
                              long tick) {
        public Observation {
            if (distance < 0 || maxHealth <= 0) throw new IllegalArgumentException("Invalid observation");
        }
    }

    public Action decide(BotProfile profile, Observation o) {
        Objects.requireNonNull(profile);
        Objects.requireNonNull(o);
        double healthRatio = o.ownHealth() / o.maxHealth();
        if (healthRatio < 0.28 && o.healingAvailable()) return Action.HEAL;
        if (o.underProjectilePressure() && o.distance() > 4.0) return Action.STRAFE_LEFT;
        if (healthRatio < 0.22 && profile.style() == BotProfile.Style.DEFENSIVE) return Action.RETREAT;
        if (o.distance() > preferredRange(profile)) return Action.APPROACH;
        if (o.holdingShield() && profile.style() == BotProfile.Style.AGGRESSIVE) return Action.RESET_SPRINT;
        if (o.attackReady() && o.distance() <= 3.4) return Action.ATTACK;
        if (profile.style() == BotProfile.Style.DEFENSIVE && o.distance() < 2.0) return Action.RETREAT;
        return (o.tick() % 2 == 0) ? Action.STRAFE_LEFT : Action.STRAFE_RIGHT;
    }

    private double preferredRange(BotProfile p) {
        return switch (p.style()) {
            case AGGRESSIVE, COMBO -> 2.2;
            case DEFENSIVE, EVASIVE -> 3.4;
            case CRYSTAL -> 4.0;
            case BALANCED -> 2.8;
        };
    }
}
