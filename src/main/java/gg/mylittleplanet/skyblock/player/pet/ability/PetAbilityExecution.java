package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecution;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PetAbilityExecution extends AbilityExecution {
    private final @NotNull PlayerPetInstance petInstance;

    public PetAbilityExecution(@NotNull AbilityExecutionContext<?> context, @NotNull PlayerPetInstance petInstance) {
        super(context);
        this.petInstance = petInstance;
    }
}
