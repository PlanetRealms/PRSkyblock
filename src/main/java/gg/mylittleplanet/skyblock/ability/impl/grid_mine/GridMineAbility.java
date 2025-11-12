package gg.mylittleplanet.skyblock.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class GridMineAbility extends Ability {
    private final @NotNull Mode mode;
    private final int width;
    private final int height;
    private final int depth;
    private final @NotNull List<@NotNull Material> whitelist;

    public GridMineAbility(float chance,
                           @NotNull Mode mode,
                           int width,
                           int height,
                           int depth,
                           @NotNull List<@NotNull Material> whitelist) {
        super(chance);
        this.mode = mode;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.whitelist = whitelist;
    }

    public enum Mode {
        MINING,
        FARMING,
        // FIXME if clients want it, will need to rename this ability to make more sense as well
        //PLACING
    }
}
