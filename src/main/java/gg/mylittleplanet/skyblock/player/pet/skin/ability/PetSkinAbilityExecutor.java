package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class PetSkinAbilityExecutor<T extends PetSkinAbility, C extends PetSkinAbilityContext<T>> {
    private final @NotNull PetSkinAbilityHandler<T, C> handler;
    private final @NotNull Map<@NotNull C, @NotNull List<@NotNull T>> appliedAbilities = new HashMap<>();

    @Unmodifiable
    public @NotNull List<@NotNull T> handle(@NotNull C context) {
        final var list = this.getFilteredAbilities(context);
        list.forEach(ability -> handler.apply(ability, context));
        if (handler.isApplyOnEquip())
            appliedAbilities.put(context, list);
        return List.copyOf(list);
    }

    public @NotNull Map<@NotNull C, @NotNull List<@NotNull T>> getAppliedAbilities(@NotNull UUID playerId) {
        return appliedAbilities.entrySet().stream()
                .filter(entry -> entry.getKey().getPetInstance().getPlayer().getPlayerId().equals(playerId))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public void unHandleAll(@NotNull C context, @NotNull List<@NotNull T> abilities) {
        abilities.forEach(ability -> handler.unApply(ability, context));
        appliedAbilities.remove(context);
    }

    protected @NotNull List<T> getAbilitiesToExecute(@NotNull C context) {
        return context.getPetInstance().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .filter(ability -> context.getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(PetSkinAbility::shouldActivate)
                .toList();
    }

    protected @NotNull List<T> getFilteredAbilities(@NotNull C context) {
        final List<T> abilities = this.getAbilitiesToExecute(context);

        if (!handler.isComparable())
            return abilities;

        // Use a list to maintain order and track processed abilities
        final List<T> result = new ArrayList<>();
        final Set<T> processed = new HashSet<>();

        for (T ability : abilities) {
            if (processed.contains(ability)) continue;

            // Collect all similar abilities in this group
            final List<T> group = new ArrayList<>();
            for (T other : abilities) {
                if (!processed.contains(other) && (ability == other || ability.isSimilar(other))) {
                    group.add(other);
                    processed.add(other);
                }
            }

            // Find the best ability in the group
            final T best = group.stream()
                    .max((a, b) -> handler.compare(context, a, b))
                    .orElseThrow(() -> new IllegalStateException("Group cannot be empty"));

            result.add(best);
        }

        return result;
    }
}
