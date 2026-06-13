package com.planetrealms.skyblock.player.fishing.event;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.fishing.FishHookInstance;
import com.planetrealms.skyblock.player.fishing.FishingLiquidType;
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
    private int minWaitTicks;
    private int maxWaitTicks;

    public PlayerStartFishingEvent(@NotNull PRPlayer player,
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
