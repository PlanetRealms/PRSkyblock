package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class FishingMinigameBossBars {
    private BossBar progressBar;
    private final FishingMinigameSlider slider;

    public FishingMinigameBossBars(@NotNull FishingMinigameSlider slider) {
        this.slider = slider;
    }

    public void showAll(@NotNull Player player) {
        this.getOrCreateProgressBar();
        slider.show(player);
        player.showBossBar(progressBar);
    }

    public void hideAll(@NotNull Player player) {
        if (progressBar != null)
            player.hideBossBar(progressBar);
        slider.hide(player);
    }

    private BossBar getOrCreateProgressBar() {
        if (progressBar == null)
            progressBar = BossBar.bossBar(
                    Component.text(""),
                    1.0f,
                    BossBar.Color.GREEN,
                    BossBar.Overlay.PROGRESS
            );
        return progressBar;
    }

    public void updateProgressBar(double remainingTicks, double maxTicks, Component title) {
        final float progress = Math.min(Math.max((float) remainingTicks / (float) maxTicks, 0f), 1f);
        final BossBar bar = this.getOrCreateProgressBar();
        bar.progress(progress);
        bar.name(title);
        bar.color(progress <= 0.2f
                ? BossBar.Color.RED
                : progress <= 0.4f
                ? BossBar.Color.YELLOW : BossBar.Color.GREEN
        );
    }

    public @NotNull Component buildProgressBarTitle(double distance,
                                                    double remainingSeconds,
                                                    boolean comboActive,
                                                    int comboStreak
    ) {
        final TextColor distanceColor = distance <= 5.0
                ? NamedTextColor.GREEN
                : distance <= 10.0 ? NamedTextColor.YELLOW : NamedTextColor.WHITE;
        final TextColor timeColor = remainingSeconds <= 2.0
                ? NamedTextColor.RED
                : remainingSeconds <= 5.0 ? NamedTextColor.YELLOW : NamedTextColor.GRAY;
        Component title = Component.text("🎣 ", NamedTextColor.AQUA)
                .append(Component.text(String.format("%.1fm", distance), distanceColor))
                .append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                .append(Component.text(String.format("%.1fs", remainingSeconds), timeColor));
        if (comboActive)
            title = title.append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("🔥" + comboStreak + "x", NamedTextColor.GOLD)
                            .decorate(TextDecoration.BOLD));
        return title;
    }

    public void reset() {
        progressBar = null;
    }
}