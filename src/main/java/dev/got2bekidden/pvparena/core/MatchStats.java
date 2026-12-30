package dev.got2bekidden.pvparena.core;

/** Per-match counters; update from confirmed game events, not predicted actions. */
public final class MatchStats {
    private int kills, deaths, hits, swings, damageDealt, damageTaken;
    private long startedAtTick, endedAtTick;

    public MatchStats(long startedAtTick) { this.startedAtTick = startedAtTick; }
    public void recordKill() { kills++; }
    public void recordDeath() { deaths++; }
    public void recordHit(int damage) { hits++; damageDealt += Math.max(0, damage); }
    public void recordSwing() { swings++; }
    public void recordDamageTaken(int damage) { damageTaken += Math.max(0, damage); }
    public void finish(long tick) { endedAtTick = Math.max(startedAtTick, tick); }
    public int kills() { return kills; }
    public int deaths() { return deaths; }
    public double accuracy() { return swings == 0 ? 0.0 : (double) hits / swings; }
    public double kdRatio() { return deaths == 0 ? kills : (double) kills / deaths; }
    public int damageDealt() { return damageDealt; }
    public int damageTaken() { return damageTaken; }
    public long durationTicks() { return Math.max(0, endedAtTick - startedAtTick); }
}
