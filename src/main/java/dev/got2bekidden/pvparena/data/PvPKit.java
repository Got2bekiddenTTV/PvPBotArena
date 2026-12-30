package dev.got2bekidden.pvparena.data;

import java.util.Arrays;
import java.util.List;

/** PvPHQ-inspired competitive practice kit catalogue. */
public enum PvPKit {
    SWORD("Sword"),
    AXE("Axe"),
    MACE("Mace"),
    SPEAR("Spear"),
    SPEAR_MACE("Spear Mace"),
    UHC("UHC"),
    NETH_POT("NethPot"),
    POT("Pot"),
    SMP("SMP"),
    DIASMP("DiaSMP"),
    MONEY_SMP("Money SMP"),
    VANILLA("Vanilla"),
    CART("Cart");

    private final String displayName;

    PvPKit(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public String commandId() {
        return switch (this) {
            case DIASMP -> "diasmp";
            default -> name().toLowerCase(java.util.Locale.ROOT);
        };
    }

    public static List<PvPKit> all() {
        return Arrays.asList(values());
    }
}
