package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class PetSkinAbilityContext<T extends PetSkinAbility<T>> {
    private final @NotNull Class<T> abilityClass;
    private final @NotNull PlayerPetInstance petInstance;
}
