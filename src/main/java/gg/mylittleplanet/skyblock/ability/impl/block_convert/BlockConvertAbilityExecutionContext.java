package gg.mylittleplanet.skyblock.ability.impl.block_convert;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

@Setter
@Getter
public class BlockConvertAbilityExecutionContext extends AbilityExecutionContext<BlockConvertAbility> {
    private final @NotNull Collection<@NotNull ItemStack> originalDrops;
    private final @NotNull List<@NotNull ItemStack> processedDrops;

    public BlockConvertAbilityExecutionContext(@NotNull Collection<@NotNull ItemStack> originalDrops,
                                               @NotNull List<@NotNull ItemStack> processedDrops) {
        super(BlockConvertAbility.class);
        this.originalDrops = originalDrops;
        this.processedDrops = processedDrops;
    }
}
