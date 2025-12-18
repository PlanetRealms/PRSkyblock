package gg.mylittleplanet.skyblock.ability.impl.sell_boost;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.event.sell.PlayerSellEvent;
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
