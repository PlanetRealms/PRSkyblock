package com.planetrealms.skyblock.player.pet.ability;

import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.ability.execution.AbilityExecution;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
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
