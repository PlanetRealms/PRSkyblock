package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class PetAbilitiesHandler<T extends Ability, C extends AbilityExecutionContext<T>>
        extends AbilitiesHandler<T, C, PetAbilityExecution> {

    public PetAbilitiesHandler(@NotNull AbilityExecutor<T, C> handler) {
        super(handler);
    }

    public @NotNull Map<@NotNull PetAbilityExecution, @NotNull List<@NotNull T>> getAppliedAbilities(@NotNull UUID playerId) {
        return appliedAbilities.entrySet().stream()
                .filter(entry -> entry.getKey().getPetInstance().getPlayer().getPlayerId().equals(playerId))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    protected @NotNull List<T> getAbilitiesToExecute(@NotNull PetAbilityExecution execution) {
        final var context = execution.getContext();
        return execution.getPetInstance().getPlayerPet().getTypeConfig().abilities().stream()
                .filter(ability -> context.getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(ability -> handler.isCorrectType((C) context, ability))
                .filter(Ability::shouldActivate)
                .toList();
    }
}
