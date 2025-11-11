package gg.mylittleplanet.skyblock.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import lombok.Getter;

@Getter
public class GridMineAbility extends BaseAbility {
    private final int width;
    private final int height;
    private final int depth;

    public GridMineAbility(float chance, int width, int height, int depth) {
        super(chance);
        this.width = width;
        this.height = height;
        this.depth = depth;
    }
}
