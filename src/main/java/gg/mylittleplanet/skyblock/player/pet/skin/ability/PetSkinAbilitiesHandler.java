package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilitiesHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

public class PetSkinAbilitiesHandler<T extends Ability, C extends AbilityExecutionContext<T>> extends PetAbilitiesHandler<T, C> {

    public PetSkinAbilitiesHandler(@NotNull AbilityExecutor<T, C> handler) {
        super(handler);
    }

    @Override
    protected @NotNull List<T> getAbilitiesToExecute(@NotNull PetAbilityExecution execution) {
        final var context = execution.getContext();
        return execution.getPetInstance().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .filter(ability -> context.getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(ability -> handler.isCorrectType((C) context, ability))
                .filter(Ability::shouldActivate)
                .toList();
    }
}
