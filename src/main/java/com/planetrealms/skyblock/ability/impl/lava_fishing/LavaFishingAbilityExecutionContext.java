package com.planetrealms.skyblock.ability.impl.lava_fishing;

import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.player.fishing.event.PlayerStartFishingEvent;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class LavaFishingAbilityExecutionContext extends AbilityExecutionContext<LavaFishingAbility> {
    private final @NotNull PlayerStartFishingEvent fishingEvent;

    public LavaFishingAbilityExecutionContext(@NotNull PlayerStartFishingEvent fishingEvent) {
        super(LavaFishingAbility.class);
        this.fishingEvent = fishingEvent;
    }
}
