package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player reels in their fishing line.
 */
@Getter
@Setter
public class PlayerFishingReelInEvent extends FishingEvent implements Cancellable {
    private boolean cancelled = false;

    public PlayerFishingReelInEvent(@NotNull MLPPlayer player,
                                    @NotNull FishHookInstance fishHookInstance) {
        super(
                player,
                fishHookInstance
        );
    }
}
