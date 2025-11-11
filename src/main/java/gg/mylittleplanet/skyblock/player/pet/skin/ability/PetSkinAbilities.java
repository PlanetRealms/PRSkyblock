package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.ability.*;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PetSkinAbilities extends AbilityRegistry<PetAbilityExecution> {
    // FIXME need to use the registry for pet abilties as well!
    public static final @NotNull PetSkinAbilities REGISTRY = new PetSkinAbilities();

    @Override
    public @NotNull <T extends Ability, C extends AbilityExecutionContext<T>, H extends AbilityExecutor<T, C>>
    AbilitiesHandler<T, C, PetAbilityExecution> createHandler(@NotNull H handler) {
        return new PetSkinAbilitiesHandler<>(handler);
    }
}
