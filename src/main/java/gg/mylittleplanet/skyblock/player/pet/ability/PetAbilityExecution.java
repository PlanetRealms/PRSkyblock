package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityContext;
import gg.mylittleplanet.skyblock.ability.AbilityExecution;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PetAbilityExecution<T extends Ability, C extends AbilityContext<T>> extends AbilityExecution<T, C> {
    private final @NotNull PlayerPetInstance petInstance;

    public PetAbilityExecution(@NotNull C context, @NotNull PlayerPetInstance petInstance) {
        super(context);
        this.petInstance = petInstance;
    }
}
