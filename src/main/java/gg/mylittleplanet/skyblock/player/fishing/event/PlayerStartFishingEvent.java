package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player starts fishing in lava.
 */
@Getter
@Setter
public class PlayerStartFishingEvent extends FishingEvent {
    private final @NotNull FishingLiquidType liquidType;
    private final @NotNull Block liquidBlock;
    private final int minWaitTicks;
    private final int maxWaitTicks;

    public PlayerStartFishingEvent(@NotNull MLPPlayer player,
                                   @NotNull FishHookInstance fishHookInstance,
                                   @NotNull FishingLiquidType liquidType,
                                   @NotNull Block liquidBlock,
                                   int minWaitTicks,
                                   int maxWaitTicks) {
        super(player, fishHookInstance);
        this.liquidType = liquidType;
        this.liquidBlock = liquidBlock;
        this.minWaitTicks = minWaitTicks;
        this.maxWaitTicks = maxWaitTicks;
    }
}
