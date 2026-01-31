package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class FishingComboTracker {
    private static final int COMBO_THRESHOLD = 3;
    private static final double COMBO_MULTIPLIER = 1.3;

    private int successCount = 0;
    private int currentCombo = 0;

    public void recordHit(@NotNull FishingHitResult result) {
        if (result.isSuccessful()) {
            successCount++;
            currentCombo++;
        } else {
            currentCombo = 0;
        }
    }

    public boolean isComboActive() {
        return currentCombo >= COMBO_THRESHOLD;
    }

    public double getMultiplier() {
        return this.isComboActive() ? COMBO_MULTIPLIER : 1.0;
    }

    public double calculatePull(@NotNull FishingHitResult result) {
        return result.getPullDistance() * this.getMultiplier();
    }

    public void reset() {
        successCount = 0;
        currentCombo = 0;
    }
}