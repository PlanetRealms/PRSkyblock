package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityApplier;
import gg.mylittleplanet.skyblock.ability.AbilityRegistry;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class PetAbilityApplier extends AbilityApplier<PetAbilityExecution, PetAbilityApplier.Source> {
    private final @NotNull PlayerPetInstance petInstance;

    public PetAbilityApplier(@NotNull MLPPlayer mlpPlayer,
                             @NotNull AbilityRegistry<PetAbilityExecution> abilityRegistry,
                             @NotNull PlayerPetInstance petInstance) {
        super(mlpPlayer, abilityRegistry);
        this.petInstance = petInstance;
    }


    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleApply(@NotNull AbilitiesHandler<T, C, PetAbilityExecution> handler, @NotNull C context) {
        ((PetAbilitiesHandler<T, C>) handler).getAppliedAbilities(mlpPlayer.getPlayerId())
                .forEach(handler::unHandleAll);
        handler.handle(new PetAbilityExecution(context, petInstance));
    }

    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleUnApply(@NotNull AbilitiesHandler<T, C, PetAbilityExecution> handler) {
        final Map<PetAbilityExecution, List<T>> entries = Map.copyOf(
                ((PetAbilitiesHandler<T, C>) handler).getAppliedAbilities(mlpPlayer.getPlayerId())
        );
        entries.forEach(handler::unHandleAll);
    }

    public enum Source {
        PET,
        PET_SKIN
    }
}
