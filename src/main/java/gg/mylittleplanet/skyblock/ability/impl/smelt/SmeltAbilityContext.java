package gg.mylittleplanet.skyblock.ability.impl.smelt;

import gg.mylittleplanet.skyblock.ability.BaseAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

@Setter
@Getter
public class SmeltAbilityContext extends BaseAbilityContext<SmeltAbility> {
    private final @NotNull SmeltAbility.DropType dropType;
    private final @NotNull Collection<@NotNull ItemStack> originalDrops;
    private final @NotNull List<@NotNull ItemStack> processedDrops;

    public SmeltAbilityContext(@NotNull SmeltAbility.DropType dropType,
                               @NotNull Collection<@NotNull ItemStack> originalDrops,
                               @NotNull List<@NotNull ItemStack> processedDrops) {
        super(SmeltAbility.class);
        this.dropType = dropType;
        this.originalDrops = originalDrops;
        this.processedDrops = processedDrops;
    }
}
