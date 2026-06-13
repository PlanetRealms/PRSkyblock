package com.planetrealms.skyblock.player.pet.ability;

import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.skyblock.ability.execution.AbilitiesHandler;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
    protected @NotNull List<@NotNull Ability> getAbilitiesToExecute(@NotNull PetAbilityExecution execution) {
        final var petList = execution.getPetInstance().getPlayerPet().getTypeConfig().abilities();
        final var skinList = this.getSkinAbilitiesToExecute(execution);
        return Stream.concat(petList.stream(), skinList.stream())
                .toList();
    }

    protected @NotNull List<Ability> getSkinAbilitiesToExecute(@NotNull PetAbilityExecution execution) {
        return execution.getPetInstance().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .toList();
    }
}
