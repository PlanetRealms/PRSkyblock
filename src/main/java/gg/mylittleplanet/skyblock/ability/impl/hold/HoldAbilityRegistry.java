package gg.mylittleplanet.skyblock.ability.impl.hold;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityRegistry;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

public class HoldAbilityRegistry extends AbilityRegistry<HoldAbilityExecution> {
    public static final @NotNull HoldAbilityRegistry REGISTRY = new HoldAbilityRegistry();

    private HoldAbilityRegistry() {
        super("hold_ability_abilities");
    }

    @Override
    public @NotNull <
            T extends Ability,
            C extends AbilityExecutionContext<T>,
            H extends AbilityExecutor<T, C>
            > AbilitiesHandler<T, C, HoldAbilityExecution> createHandler(@NotNull H handler) {
        return new HoldAbilitiesHandler<>(handler);
    }
}
