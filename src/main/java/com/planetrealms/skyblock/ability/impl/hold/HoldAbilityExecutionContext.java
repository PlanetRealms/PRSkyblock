package com.planetrealms.skyblock.ability.impl.hold;

import com.planetrealms.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
public class HoldAbilityExecutionContext extends PlayerAbilityExecutionContext<HoldAbility> {
    private final @Nullable ItemStack itemStack;

    public HoldAbilityExecutionContext(@NotNull PRPlayer player, @Nullable ItemStack itemStack) {
        super(HoldAbility.class, player);
        this.itemStack = itemStack;
    }
}
