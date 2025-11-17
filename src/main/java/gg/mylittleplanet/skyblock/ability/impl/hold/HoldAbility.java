package gg.mylittleplanet.skyblock.ability.impl.hold;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class HoldAbility extends Ability {
    private final @NotNull List<@NotNull Material> items;
    private final @NotNull List<@NotNull Ability> abilities;

    public HoldAbility(float chance, @NotNull List<@NotNull Material> items, @NotNull List<@NotNull Ability> abilities) {
        super(chance);
        this.items = items;
        this.abilities = abilities;
    }
}
