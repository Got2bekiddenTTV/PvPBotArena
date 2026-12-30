package dev.got2bekidden.pvparena.core;

import java.util.List;

public record TrainingDrill(String id, String name, String objective, int targetScore) {
    public static List<TrainingDrill> builtIns() {
        return List.of(
            new TrainingDrill("aim", "Aim & Tracking", "Keep the crosshair on a moving target.", 100),
            new TrainingDrill("combos", "Combo Practice", "Land consecutive hits without losing pressure.", 10),
            new TrainingDrill("movement", "Movement & Strafing", "Dodge attacks while maintaining range.", 30),
            new TrainingDrill("block_clutch", "Block Clutch", "Place a block to prevent a fall.", 5),
            new TrainingDrill("mlg", "MLG Water Bucket", "Land a water bucket clutch.", 5),
            new TrainingDrill("crystal", "Crystal PvP", "Practice safe crystal placement and spacing.", 20),
            new TrainingDrill("bridging", "Bridging", "Build a safe bridge to the target.", 50),
            new TrainingDrill("reaction", "Reaction Time", "Respond to a visual cue quickly.", 10)
        );
    }
}
