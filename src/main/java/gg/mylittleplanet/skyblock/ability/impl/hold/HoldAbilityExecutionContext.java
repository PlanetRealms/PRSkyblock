package gg.mylittleplanet.skyblock.ability.impl.hold;

import gg.mylittleplanet.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
public class HoldAbilityExecutionContext extends PlayerAbilityExecutionContext<HoldAbility> {
    private final @Nullable ItemStack itemStack;

    public HoldAbilityExecutionContext(@NotNull MLPPlayer player, @Nullable ItemStack itemStack) {
        super(HoldAbility.class, player);
        this.itemStack = itemStack;
    }
}
