package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityContext;
import gg.mylittleplanet.skyblock.ability.AbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

public class PetSkinAbilityExecutor<T extends Ability, C extends AbilityContext<T>> extends PetAbilityExecutor<T, C> {

    public PetSkinAbilityExecutor(@NotNull AbilityHandler<T, C> handler) {
        super(handler);
    }

    @Override
    protected @NotNull List<T> getAbilitiesToExecute(@NotNull PetAbilityExecution<T, C> execution) {
        final var context = execution.getContext();
        return execution.getPetInstance().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .filter(ability -> context.getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(ability -> handler.isCorrectType(context, ability))
                .filter(Ability::shouldActivate)
                .toList();
    }
}
