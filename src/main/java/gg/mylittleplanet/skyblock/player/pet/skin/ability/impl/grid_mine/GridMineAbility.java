package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class GridMineAbility extends PetSkinAbility {
    private final int width;
    private final int height;
    private final int depth;

    public GridMineAbility(float chance, int width, int height, int depth) {
        super(chance);
        this.width = width;
        this.height = height;
        this.depth = depth;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof GridMineAbility;
    }
}
