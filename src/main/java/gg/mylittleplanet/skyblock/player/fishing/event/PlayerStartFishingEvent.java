package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player starts fishing in lava.
 */
@Getter
@Setter
public class PlayerStartFishingEvent extends FishingEvent {
    private final @NotNull ArmorStand carrier;
    private final @NotNull FishingLiquidType liquidType;
    private final @NotNull Block liquidBlock;
    private final int minWaitTicks;
    private final int maxWaitTicks;

    public PlayerStartFishingEvent(@NotNull PlayerThrowFishingHookEvent event,
                                   @NotNull ArmorStand carrier,
                                   @NotNull FishingLiquidType liquidType,
                                   @NotNull Block liquidBlock,
                                   int minWaitTicks,
                                   int maxWaitTicks) {
        super(
                event.getPlayer(),
                event.getHook(),
                event.getHand(),
                event.getFishingRod()
        );
        this.carrier = carrier;
        this.liquidType = liquidType;
        this.liquidBlock = liquidBlock;
        this.minWaitTicks = minWaitTicks;
        this.maxWaitTicks = maxWaitTicks;
    }
}
