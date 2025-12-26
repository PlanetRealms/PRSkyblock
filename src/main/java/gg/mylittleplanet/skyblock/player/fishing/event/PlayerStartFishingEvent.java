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
public class PlayerStartFishingEvent extends FishingEvent {
    private final @NotNull ArmorStand carrier;
    private final int minWaitTicks;
    private final int maxWaitTicks;

    public PlayerStartFishingEvent(@NotNull PlayerThrowFishingHookEvent event,
                                   @NotNull ArmorStand carrier,
                                   int minWaitTicks,
                                   int maxWaitTicks) {
        super(
                event.getPlayer(),
                event.getHook(),
                event.getHand(),
                event.getFishingRod()
        );
        this.carrier = carrier;
        this.minWaitTicks = minWaitTicks;
        this.maxWaitTicks = maxWaitTicks;
    }
}
