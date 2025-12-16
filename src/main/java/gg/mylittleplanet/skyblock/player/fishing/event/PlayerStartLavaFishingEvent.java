package gg.mylittleplanet.skyblock.player.fishing.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.ArmorStand;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player starts fishing in lava.
 */
@Getter
@Setter
public class PlayerStartLavaFishingEvent extends FishingEvent {

    public PlayerStartLavaFishingEvent(@NotNull PlayerThrowFishingHookEvent event) {
        super(
                event.getPlayer(),
                event.getHook(),
                event.getHand(),
                event.getFishingRod()
        );
    }
}
