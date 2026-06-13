package com.planetrealms.skyblock.ability.impl.sell_boost;

import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.player.event.sell.PlayerSellEvent;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class SellBoostAbilityExecutionContext extends AbilityExecutionContext<SellBoostAbility> {
    private final @NotNull PlayerSellEvent event;

    public SellBoostAbilityExecutionContext(@NotNull PlayerSellEvent event) {
        super(SellBoostAbility.class);
        this.event = event;
    }
}
