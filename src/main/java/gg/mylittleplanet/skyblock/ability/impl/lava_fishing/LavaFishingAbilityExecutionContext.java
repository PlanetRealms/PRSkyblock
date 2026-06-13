package gg.mylittleplanet.skyblock.ability.impl.lava_fishing;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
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
