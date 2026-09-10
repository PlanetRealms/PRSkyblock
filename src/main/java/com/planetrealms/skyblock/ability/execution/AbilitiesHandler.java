package com.planetrealms.skyblock.ability.execution;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.ability.Ability;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Handles the execution of abilities using a specified AbilityExecutor.
 *
 * @param <T> the type of Ability
 * @param <C> the type of AbilityExecutionContext
 * @param <E> the type of AbilityExecution
 */
@RequiredArgsConstructor
public abstract class AbilitiesHandler<T extends Ability, C extends AbilityExecutionContext<T>, E extends AbilityExecution> {
    protected final @NotNull AbilityExecutor<T, C> executor;
    protected final @NotNull Map<@NotNull E, @NotNull List<@NotNull T>> appliedAbilities = new HashMap<>();

    @Unmodifiable
    public @NotNull List<@NotNull T> handle(@NotNull E execution) {
        final var list = new ArrayList<>(this.getFilteredAbilities(execution));
        DEBUG_LOGGER.debug(
                DebugSourceImpl.ABILITY,
                String.format("Handling %d abilities for execution %s", list.size(), execution)
        );
        list.removeIf(ability -> !executor.apply(ability, (C) execution.getContext()));
        DEBUG_LOGGER.debug(
                DebugSourceImpl.ABILITY,
                String.format("Applied %d abilities for execution %s", list.size(), execution)
        );
        if (executor.isApplyOnEquip())
            appliedAbilities.put(execution, list);

        return List.copyOf(list);
    }

    public void unHandleAll(@NotNull E execution, @NotNull List<@NotNull T> abilities) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.ABILITY,
                String.format("Unhandling %d abilities for execution %s", abilities.size(), execution)
        );
        abilities.forEach(ability -> executor.unApply(ability, (C) execution.getContext()));
        appliedAbilities.remove(execution);
    }

    protected abstract @NotNull List<@NotNull Ability> getAbilitiesToExecute(@NotNull E execution);

    protected @NotNull List<@NotNull T> getFilteredAbilities(@NotNull E execution) {
        final List<T> abilities = this.getAbilitiesToExecute(execution)
                .stream()
                .filter(ability -> execution.getContext().getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(ability -> executor.isCorrectType((C) execution.getContext(), ability))
                .filter(Ability::shouldActivate)
                .toList();

        // If handler isn't comparable, return all abilities as-is
        if (!executor.isComparable()) return abilities;

        // Create a custom grouping collector that groups by similarity
        return abilities.stream()
                .collect(Collectors.groupingBy(
                        ability -> abilities.stream()
                                .filter(ability::isSameAs)
                                .findFirst()
                                .orElse(ability),
                        LinkedHashMap::new,
                        Collectors.toList()
                ))
                .values().stream()
                .map(group -> group.stream()
                        .max((a, b) -> executor.compare((C) execution.getContext(), a, b))
                        .orElseThrow()
                )
                .collect(Collectors.toList());
    }
}
