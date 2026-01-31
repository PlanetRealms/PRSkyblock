package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import lombok.Getter;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
public class FishingMinigameFeedback {
    private @Nullable BossBar.Color flashColor = null;
    private int flashTicksRemaining = 0;

    public void trigger(@NotNull FishingHitResult result) {
        this.flashColor = result.getFlashColor();
        this.flashTicksRemaining = result.getFlashTicksDuration();
    }

    public void tick() {
        if (flashTicksRemaining > 0) {
            flashTicksRemaining--;
            if (flashTicksRemaining == 0)
                flashColor = null;
        }
    }

    public boolean isFlashing() {
        return flashTicksRemaining > 0;
    }

    public void playHitSound(@NotNull Player player, @NotNull FishingHitResult result) {
        switch (result) {
            case PERFECT -> player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.5f);
            case NORMAL -> player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 1.2f);
            case MISS -> player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
        }
    }

    public void playCatchSound(@NotNull Player player) {
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
    }

    public void playEscapeSound(@NotNull Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_FISH_SWIM, 1.0f, 0.8f);
    }

    public void reset() {
        this.flashColor = null;
        this.flashTicksRemaining = 0;
    }
}