package com.planetrealms.skyblock.player.fishing.event;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerEvent;
import com.planetrealms.skyblock.player.fishing.FishHookInstance;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class FishingEvent extends PRPlayerEvent {
    private final @NotNull FishHookInstance fishHookInstance;

    public FishingEvent(@NotNull PRPlayer player,
                        @NotNull FishHookInstance fishHookInstance) {
        super(player);
        this.fishHookInstance = fishHookInstance;
    }
}
