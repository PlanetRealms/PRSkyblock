package gg.mylittleplanet.skyblock.ability.impl.sell_boost;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class SellBoostAbility extends Ability {
    private final @NotNull List<@NotNull Material> applicableMaterials;
    private final float multiplier;

    public SellBoostAbility(float chance,
                            @NotNull List<@NotNull Material> applicableMaterials,
                            float multiplier) {
        super(chance);
        this.applicableMaterials = applicableMaterials;
        this.multiplier = multiplier;
    }
}
