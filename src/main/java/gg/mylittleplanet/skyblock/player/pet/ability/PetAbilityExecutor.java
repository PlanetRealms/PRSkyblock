package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityContext;
import gg.mylittleplanet.skyblock.ability.AbilityExecutor;
import gg.mylittleplanet.skyblock.ability.AbilityHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class PetAbilityExecutor<T extends Ability, C extends AbilityContext<T>>
        extends AbilityExecutor<T, C, PetAbilityExecution<T, C>> {
    public PetAbilityExecutor(@NotNull AbilityHandler<T, C> handler) {
        super(handler);
    }

    public @NotNull Map<@NotNull PetAbilityExecution<T, C>, @NotNull List<@NotNull T>> getAppliedAbilities(@NotNull UUID playerId) {
        return appliedAbilities.entrySet().stream()
                .filter(entry -> entry.getKey().getPetInstance().getPlayer().getPlayerId().equals(playerId))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    protected @NotNull List<T> getAbilitiesToExecute(@NotNull PetAbilityExecution<T, C> execution) {
        final var context = execution.getContext();
        return execution.getPetInstance().getPlayerPet().getTypeConfig().abilities().stream()
                .filter(ability -> context.getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(ability -> handler.isCorrectType(context, ability))
                .filter(Ability::shouldActivate)
                .toList();
    }
}
