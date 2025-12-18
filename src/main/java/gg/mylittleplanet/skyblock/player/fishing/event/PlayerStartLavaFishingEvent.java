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
    private final @NotNull ArmorStand carrier;

    public PlayerStartLavaFishingEvent(@NotNull PlayerThrowFishingHookEvent event, @NotNull ArmorStand carrier) {
        super(
                event.getPlayer(),
                event.getHook(),
                event.getHand(),
                event.getFishingRod()
        );
        this.carrier = carrier;
    }
}
