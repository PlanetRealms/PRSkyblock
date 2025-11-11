package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import gg.mylittleplanet.skyblock.ability.BaseAbilityContext;
import gg.mylittleplanet.skyblock.ability.BaseAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.BaseAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class PetSkinAbilityExecutor<T extends BaseAbility, C extends BaseAbilityContext<T>>
        extends BaseAbilityExecutor<T, C, PetAbilityExecution<T, C>> {

    public PetSkinAbilityExecutor(@NotNull BaseAbilityHandler<T, C> handler) {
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
        return execution.getPetInstance().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .filter(ability -> context.getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(ability -> handler.isCorrectType(context, ability))
                .filter(BaseAbility::shouldActivate)
                .toList();
    }



}
