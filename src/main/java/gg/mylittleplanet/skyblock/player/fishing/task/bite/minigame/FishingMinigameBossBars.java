package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class FishingMinigameBossBars {

    private final BossBar progressBar;
    private final FishingMinigameSlider slider;

    public FishingMinigameBossBars(@NotNull FishingMinigameSlider slider) {
        this.progressBar = BossBar.bossBar(
                Component.text(""),
                1.0f,
                BossBar.Color.BLUE,
                BossBar.Overlay.PROGRESS
        );
        this.slider = slider;
    }

    public void showAll(@NotNull Player player) {
        slider.show(player);
        player.showBossBar(progressBar);
    }

    public void hideAll(@NotNull Player player) {
        if (progressBar != null) player.hideBossBar(progressBar);
        slider.hide(player);
    }

    public void updateProgressBar(double catchProgress01, @NotNull FishingLiquidType liquidType, @NotNull Component title) {
        final float progress = (float) Math.min(Math.max(catchProgress01, 0.0), 1.0);
        progressBar.progress(progress);
        progressBar.name(title);

        // Requested: red for lava, blue for water
        progressBar.color(liquidType == FishingLiquidType.LAVA ? BossBar.Color.RED : BossBar.Color.BLUE);
    }

    public @NotNull Component buildProgressBarTitle(
            @NotNull FishingLiquidType liquidType,
            double elapsedSeconds,
            boolean comboActive,
            int comboStreak
    ) {
        // elapsed time color (you can tweak this if you want different thresholds)
        final TextColor timeColor =
                elapsedSeconds >= 10.0 ? NamedTextColor.YELLOW :
                        NamedTextColor.GRAY;

        Component title = Component.text("🎣 ", liquidType == FishingLiquidType.LAVA ? NamedTextColor.RED : NamedTextColor.AQUA)
                .append(Component.text(String.format("%.1fs", elapsedSeconds), timeColor));

        if (comboActive) {
            title = title.append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("🔥" + comboStreak + "x", NamedTextColor.GOLD)
                            .decorate(TextDecoration.BOLD));
        }

        return title;
    }
}