package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import lombok.Getter;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;

public class FishingMinigameSlider {
    private static final double CURSOR_BASE_SPEED = 0.02;
    private static final double CURSOR_MAX_SPEED = 0.045;
    private static final double SPEED_SCALING_PER_SUCCESS = 0.0015;
    private static final TextColor COLOR_EMPTY = TextColor.color(50, 50, 50);
    private static final TextColor COLOR_ZONE = TextColor.color(85, 255, 85);
    private static final TextColor COLOR_PERFECT = TextColor.color(255, 200, 0);

    @Getter
    private double cursorPosition = 0.5;
    private int cursorDirection = 1;
    private double cursorSpeed = CURSOR_BASE_SPEED;
    private @NotNull FishingMinigamePullZone currentPullZone;

    private final @NotNull BossBar bossBar;

    public FishingMinigameSlider() {
        this.currentPullZone = FishingMinigamePullZone.randomize();
        this.bossBar = BossBar.bossBar(
                buildSliderTitle(),
                (float) cursorPosition,
                BossBar.Color.WHITE,
                BossBar.Overlay.PROGRESS
        );
    }

    public void show(@NotNull Player player) {
        player.showBossBar(bossBar);
    }

    public void hide(@NotNull Player player) {
        player.hideBossBar(bossBar);
    }

    public void tick(@Nullable FishingMinigameFeedback feedback, int successCount) {
        this.updateCursor(successCount);
        this.updateBossBar(feedback);
    }

    private void updateCursor(int successCount) {
        cursorPosition += cursorSpeed * cursorDirection;
        if (cursorPosition >= 1.0) {
            cursorPosition = 1.0;
            cursorDirection = -1;
            this.randomizeSpeed(successCount);
        } else if (cursorPosition <= 0.0) {
            cursorPosition = 0.0;
            cursorDirection = 1;
            this.randomizeSpeed(successCount);
        }
    }

    private void randomizeSpeed(int successCount) {
        final double difficultyBonus = successCount * SPEED_SCALING_PER_SUCCESS;
        final double baseSpeed = Math.min(CURSOR_BASE_SPEED + difficultyBonus, CURSOR_MAX_SPEED);
        final double variance = baseSpeed * 0.25;
        cursorSpeed = baseSpeed + ThreadLocalRandom.current().nextDouble(-variance, variance);
    }

    public void randomizeZone() {
        this.currentPullZone = FishingMinigamePullZone.randomize();
    }

    private void updateBossBar(@Nullable FishingMinigameFeedback feedback) {
        bossBar.progress((float) Math.min(Math.max(cursorPosition, 0.0), 1.0));
        bossBar.name(buildSliderTitle());
        BossBar.Color color = BossBar.Color.WHITE;

        if (feedback != null && feedback.isFlashing()) {
            if (feedback.getFlashColor() != null)
                color = feedback.getFlashColor();
        } else {
            if (currentPullZone.containsPerfect(cursorPosition))
                color = BossBar.Color.YELLOW;
            else if (currentPullZone.containsTarget(cursorPosition))
                color = BossBar.Color.GREEN;
        }
        bossBar.color(color);
    }

    public @NotNull FishingHitResult checkHit() {
        return currentPullZone.evaluate(cursorPosition);
    }

    public @NotNull Component buildSliderTitle() {
        int segs = FishingMinigamePullZone.sliderSegments();
        int zoneStartIdx = currentPullZone.targetStartIndex();
        int zoneEndIdx = currentPullZone.targetEndIndex();
        int perfectStartIdx = currentPullZone.perfectStartIndex();
        int perfectEndIdx = currentPullZone.perfectEndIndex();

        final TextComponent.Builder builder = Component.text();
        for (int i = 0; i < segs; i++) {
            TextColor color;
            if (i >= perfectStartIdx && i < perfectEndIdx)
                color = COLOR_PERFECT;
            else if (i >= zoneStartIdx && i < zoneEndIdx)
                color = COLOR_ZONE;
            else color = COLOR_EMPTY;
            builder.append(Component.text("█", color));
        }
        return builder.build();
    }

    public void reset() {
        cursorPosition = 0.5;
        cursorDirection = 1;
        cursorSpeed = CURSOR_BASE_SPEED;
        this.randomizeZone();
    }
}