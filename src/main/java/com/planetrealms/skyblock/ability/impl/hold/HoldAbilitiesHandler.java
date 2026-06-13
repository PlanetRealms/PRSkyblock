package com.planetrealms.skyblock.ability.impl.hold;

import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.skyblock.ability.execution.AbilitiesHandler;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class HoldAbilitiesHandler<T extends Ability, C extends AbilityExecutionContext<T>>
        extends AbilitiesHandler<T, C, HoldAbilityExecution> {

    public HoldAbilitiesHandler(@NotNull AbilityExecutor<T, C> executor) {
        super(executor);
    }

    public @NotNull Map<@NotNull HoldAbilityExecution, @NotNull List<@NotNull T>> getAppliedAbilities(@NotNull UUID playerId) {
        return appliedAbilities.entrySet().stream()
                .filter(entry -> entry.getKey().getPlayer().getPlayerId().equals(playerId))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    protected @NotNull List<@NotNull Ability> getAbilitiesToExecute(@NotNull HoldAbilityExecution execution) {
        return execution.getHoldAbility().getAbilities();
    }
}
