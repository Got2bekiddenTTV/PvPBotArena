package dev.got2bekidden.pvparena.data;

import java.util.Arrays;
import java.util.List;

public enum PvPKit {
    SMP("SMP"),
    DIAMOND_SMP("Diamond SMP"),
    UHC("UHC"),
    NETH_POT("Neth Pot"),
    DIAMOND_POT("Diamond Pot"),
    SWORD_AXE("Sword & Axe");

    private final String displayName;
    PvPKit(String displayName) { this.displayName = displayName; }
    public String displayName() { return displayName; }
    public static List<PvPKit> all() { return Arrays.asList(values()); }
}
