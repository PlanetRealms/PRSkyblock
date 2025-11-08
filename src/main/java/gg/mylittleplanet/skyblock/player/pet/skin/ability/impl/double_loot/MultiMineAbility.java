package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class MultiMineAbility extends PetSkinAbility {
    private final int amount;
    private final @NotNull List<@NotNull Material> whitelist;
    private final @NotNull List<@NotNull Material> blacklist;

    public MultiMineAbility(float chance,
                            int amount,
                            @NotNull List<@NotNull Material> whitelist,
                            @NotNull List<@NotNull Material> blacklist) {
        super(chance);
        this.amount = amount;
        this.whitelist = whitelist;
        this.blacklist = blacklist;
    }

    public boolean isViableBlock(@NotNull Block block) {
        final Material material = block.getType();

        if (!this.whitelist.isEmpty() && !this.whitelist.contains(material))
            return false;

        return !this.blacklist.contains(material);
    }
}
