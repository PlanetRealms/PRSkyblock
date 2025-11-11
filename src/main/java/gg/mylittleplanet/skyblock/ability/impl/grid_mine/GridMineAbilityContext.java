package gg.mylittleplanet.skyblock.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.ability.PlayerAbilityContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@Setter
@Getter
public class GridMineAbilityContext extends PlayerAbilityContext<GridMineAbility> {
    private final @NotNull Block block;
    private final @NotNull Set<@NotNull Block> blocksToBreak;

    public GridMineAbilityContext(@NotNull MLPPlayer player,
                                  @NotNull Block block,
                                  @NotNull Set<@NotNull Block> blocksToBreak) {
        super(GridMineAbility.class, player);
        this.block = block;
        this.blocksToBreak = blocksToBreak;
    }
}
