package gg.mylittleplanet.skyblock.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@Setter
@Getter
public class GridMineAbilityExecutionContext extends PlayerAbilityExecutionContext<GridMineAbility> {
    private final @NotNull GridMineAbility.Mode mode;
    private final @NotNull Block block;
    private final @NotNull Set<@NotNull Block> blocksToBreak;

    public GridMineAbilityExecutionContext(@NotNull MLPPlayer player,
                                           @NotNull GridMineAbility.Mode mode,
                                           @NotNull Block block,
                                           @NotNull Set<@NotNull Block> blocksToBreak) {
        super(GridMineAbility.class, player);
        this.mode = mode;
        this.block = block;
        this.blocksToBreak = blocksToBreak;
    }
}
