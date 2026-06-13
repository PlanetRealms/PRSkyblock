package com.planetrealms.skyblock.player.pet.ability;

import com.planetrealms.skyblock.ability.*;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.ability.execution.AbilitiesHandler;
import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

public class PetAbilities extends AbilityRegistry<PetAbilityExecution> {
    public static final @NotNull PetAbilities REGISTRY = new PetAbilities();

    private PetAbilities() {
        super("pet_abilities");
    }

    @Override
    public @NotNull <T extends Ability, C extends AbilityExecutionContext<T>, H extends AbilityExecutor<T, C>>
    AbilitiesHandler<T, C, PetAbilityExecution> createHandler(@NotNull H handler) {
        return new PetAbilitiesHandler<>(handler);
    }
}
