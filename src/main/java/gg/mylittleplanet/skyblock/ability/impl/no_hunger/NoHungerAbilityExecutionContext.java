package gg.mylittleplanet.skyblock.ability.impl.no_hunger;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class NoHungerAbilityExecutionContext extends AbilityExecutionContext<NoHungerAbility> {
    private final @NotNull FoodLevelChangeEvent foodEvent;

    public NoHungerAbilityExecutionContext(@NotNull FoodLevelChangeEvent foodEvent) {
        super(NoHungerAbility.class);
        this.foodEvent = foodEvent;
    }
}
