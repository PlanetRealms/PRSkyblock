package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

// FIXME need some way to unapply abilities after they were applied
@RequiredArgsConstructor
public class PetSkinAbilityExecutor<T extends PetSkinAbility, C extends PetSkinAbilityContext<T>> {
    private final @NotNull PetSkinAbilityHandler<T, C> handler;

    public void handle(@NotNull C context) {
        System.out.println("HANDLE EXECUTION OF PET SKIN ABILITIES FOR " + context.getAbilityClass().getSimpleName());
        System.out.println("ABILITIES ON PET: " + context.getPetInstance().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .map(ability -> ability.getClass().getSimpleName())
                .toList()
        );
        this.getFilteredAbilities(context).forEach(ability -> {
            System.out.println("Executing best pet skin ability: " + ability.getClass().getSimpleName());
            handler.handle(ability, context);
        });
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

        // check if class is comparable
        if (context.getAbilityClass().isAssignableFrom(Comparable.class)) {
            return abilities.stream()
                    // only run the best ability of its type
                    // if we want to run all the abilities some day, we can remove this line,
                    // and it should still work because the handlers handle the context properly
                    .max((a, b) -> ((Comparable<T>) a).compareTo(b))
                    .map(List::of)
                    .orElse(List.of());
        }

        return abilities;
    }
}
