package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import gg.mylittleplanet.skyblock.ability.BaseAbilityContext;
import gg.mylittleplanet.skyblock.ability.BaseAbilityExecution;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PetAbilityExecution<T extends BaseAbility, C extends BaseAbilityContext<T>> extends BaseAbilityExecution<T, C> {
    private final @NotNull PlayerPetInstance petInstance;

    public PetAbilityExecution(@NotNull C context, @NotNull PlayerPetInstance petInstance) {
        super(context);
        this.petInstance = petInstance;
    }
}
