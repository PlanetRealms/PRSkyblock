package com.planetrealms.skyblock.ability.impl.hold;

import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.skyblock.ability.AbilityRegistry;
import com.planetrealms.skyblock.ability.execution.AbilitiesHandler;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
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
