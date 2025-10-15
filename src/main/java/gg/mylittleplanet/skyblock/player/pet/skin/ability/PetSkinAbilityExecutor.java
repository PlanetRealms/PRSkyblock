package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@RequiredArgsConstructor
public class PetSkinAbilityExecutor<T extends PetSkinAbility<T>, C extends PetSkinAbilityContext<T>> {
    private final PetSkinAbilityHandler<T, C> handler;

    public void handle(@NotNull C context) {
        System.out.println("HANDLE EXECUTION OF PET SKIN ABILITIES FOR " + context.getAbilityClass().getSimpleName());
        System.out.println("ABILITIES ON PET: " + context.getPetInstance().getPlayerPet().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .map(ability -> ability.getClass().getSimpleName())
                .toList()
        );
        context.getPetInstance().getPlayerPet().getEquippedSkinItems().values().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.abilities().stream())
                .filter(ability -> context.getAbilityClass().isAssignableFrom(ability.getClass()))
                .map(ability -> (T) ability)
                .filter(PetSkinAbility::shouldActivate)
                // only run the best ability of its type
                // if we want to run all the abilities some day, we can remove this line,
                // and it should still work because the handlers handle the context properly
                .reduce((a, b) -> a.isBetterThan(b) ? a : b)
                .ifPresent(bestAbility -> {
                    System.out.println("Executing best pet skin ability: " + bestAbility.getClass().getSimpleName());
                    handler.handle(bestAbility, context);
                });
    }
}
