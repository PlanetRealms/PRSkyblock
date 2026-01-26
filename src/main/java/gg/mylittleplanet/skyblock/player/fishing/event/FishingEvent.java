package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class FishingEvent extends MLPPlayerEvent {
    private final @NotNull FishHookInstance fishHookInstance;

    public FishingEvent(@NotNull MLPPlayer player,
                        @NotNull FishHookInstance fishHookInstance) {
        super(player);
        this.fishHookInstance = fishHookInstance;
    }
}
