package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.*;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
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
