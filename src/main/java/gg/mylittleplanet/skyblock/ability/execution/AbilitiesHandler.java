package gg.mylittleplanet.skyblock.ability.execution;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles the execution of abilities using a specified AbilityExecutor.
 *
 * @param <T> the type of Ability
 * @param <C> the type of AbilityExecutionContext
 * @param <E> the type of AbilityExecution
 */
@RequiredArgsConstructor
public abstract class AbilitiesHandler<T extends Ability, C extends AbilityExecutionContext<T>, E extends AbilityExecution> {
    protected final @NotNull AbilityExecutor<T, C> handler;
    protected final @NotNull Map<@NotNull E, @NotNull List<@NotNull T>> appliedAbilities = new HashMap<>();

    @Unmodifiable
    public @NotNull List<@NotNull T> handle(@NotNull E execution) {
        final var list = this.getFilteredAbilities(execution);
        list.forEach(ability -> handler.apply(ability, (C) execution.getContext()));
        if (handler.isApplyOnEquip())
            appliedAbilities.put(execution, list);

        System.out.println("Applied abilities: " + list.stream().map(Ability::toString).collect(Collectors.toList()));
        return List.copyOf(list);
    }

    public void unHandleAll(@NotNull E execution, @NotNull List<@NotNull T> abilities) {
        abilities.forEach(ability -> handler.unApply(ability, (C) execution.getContext()));
        appliedAbilities.remove(execution);
    }

    protected abstract @NotNull List<T> getAbilitiesToExecute(@NotNull E execution);

    protected @NotNull List<T> getFilteredAbilities(@NotNull E execution) {
        final List<T> abilities = this.getAbilitiesToExecute(execution);

        // If handler isn't comparable, return all abilities as-is
        if (!handler.isComparable()) return abilities;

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
                        .max((a, b) -> handler.compare((C) execution.getContext(), a, b))
                        .orElseThrow()
                )
                .collect(Collectors.toList());
    }
}
