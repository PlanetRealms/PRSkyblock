package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.*;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PetAbilities extends AbilityRegistry<PetAbilityExecution> {
    public static final @NotNull PetAbilities REGISTRY = new PetAbilities();

    @Override
    public @NotNull <T extends Ability, C extends AbilityExecutionContext<T>, H extends AbilityExecutor<T, C>>
    AbilitiesHandler<T, C, PetAbilityExecution> createExecutor(@NotNull H handler) {
        return new PetAbilitiesHandler<>(handler);
    }
}
