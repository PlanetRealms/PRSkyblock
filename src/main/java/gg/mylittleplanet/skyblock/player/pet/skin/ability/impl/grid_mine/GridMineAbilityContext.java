package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@Setter
@Getter
public class GridMineAbilityContext extends PetSkinAbilityContext<GridMineAbility> {
    private final @NotNull Block block;
    private final @NotNull Set<@NotNull Block> blocksToBreak;

    public GridMineAbilityContext(@NotNull PlayerPetInstance petInstance,
                                  @NotNull Block block,
                                  @NotNull Set<@NotNull Block> blocksToBreak) {
        super(GridMineAbility.class, petInstance);
        this.block = block;
        this.blocksToBreak = blocksToBreak;
    }
}
