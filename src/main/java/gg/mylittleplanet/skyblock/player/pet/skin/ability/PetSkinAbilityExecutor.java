package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

// FIXME need some way to unapply abilities after they were applied
@RequiredArgsConstructor
public class PetSkinAbilityExecutor<T extends PetSkinAbility, C extends PetSkinAbilityContext<T>> {
    private final @NotNull PetSkinAbilityHandler<T, C> handler;
    private final @NotNull Map<@NotNull C, @NotNull List<@NotNull T>> appliedAbilities = new HashMap<>();

    @Unmodifiable
    public @NotNull List<@NotNull T> handle(@NotNull C context) {
        final var list = this.getFilteredAbilities(context);
        list.forEach(ability -> {
            System.out.println("Executing best pet skin ability: " + ability.getClass().getSimpleName());
            handler.apply(ability, context);
        });
        // FIXME adding all abilities even instant ones that shouldn't be tracked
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
        final Queue<T> abilities = new ArrayDeque<>(this.getAbilitiesToExecute(context));
        // System.out.println("ABILITIES TO EXEC: " + abilities);
        final Multimap<Integer, T> groups = HashMultimap.create();

        final AtomicInteger index = new AtomicInteger();
        while (!abilities.isEmpty()) {
            final T ability = abilities.remove();

            final int value = index.getAndIncrement();
            groups.put(value, ability);

            if (!handler.isComparable()) continue;

            abilities.removeIf(other -> {
                final boolean result = ability.isSimilar(other);
                if (result)
                    groups.put(value, other);

                return result;
            });
        }

        // System.out.println("GROUPS = " + groups.asMap());

        final List<T> sorted = groups.asMap().values().stream()
                .map(group -> group.stream()
                        .max((a, b) -> handler.compare(context, a, b))
                        .orElseThrow()
                )
                .collect(Collectors.toList());

        // System.out.println("SORTED = " + sorted);
        return sorted;
    }
}
