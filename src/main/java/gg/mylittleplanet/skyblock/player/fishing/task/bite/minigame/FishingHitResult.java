package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.bossbar.BossBar;

@Getter
@RequiredArgsConstructor
public enum FishingHitResult {
    PERFECT(3.0, 50L, 5, BossBar.Color.YELLOW),
    NORMAL(1.5, 30L, 4, BossBar.Color.GREEN),
    MISS(0.0, 0L, 5, BossBar.Color.RED);

    private final double pullDistance;
    private final long timeExtension;
    private final int flashTicksDuration;
    private final BossBar.Color flashColor;

    public boolean isSuccessful() {
        return this == PERFECT || this == NORMAL;
    }
}