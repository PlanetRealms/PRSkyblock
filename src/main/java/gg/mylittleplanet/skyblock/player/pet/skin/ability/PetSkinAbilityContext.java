package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

@RequiredArgsConstructor
@Getter
public abstract class PetSkinAbilityContext<T extends PetSkinAbility> {
    private final @NotNull Class<T> abilityClass;
    private final @NotNull Predicate<@NotNull T> abilityPredicate;
    private final @NotNull PlayerPetInstance petInstance;

    public PetSkinAbilityContext(@NotNull Class<T> abilityClass, @NotNull PlayerPetInstance petInstance) {
        this.abilityClass = abilityClass;
        this.abilityPredicate = ability -> true;
        this.petInstance = petInstance;
    }
}
