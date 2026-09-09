package com.planetrealms.skyblock.player.pet.ability;

import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.skyblock.ability.AbilityApplier;
import com.planetrealms.skyblock.ability.AbilityRegistry;
import com.planetrealms.skyblock.ability.execution.AbilitiesHandler;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class PetAbilityApplier extends AbilityApplier<PetAbilityExecution, PetAbilityApplier.Source> {
    private final @NotNull PlayerPetInstance petInstance;

    public PetAbilityApplier(@NotNull PRPlayer prPlayer,
                             @NotNull AbilityRegistry<PetAbilityExecution> abilityRegistry,
                             @NotNull PlayerPetInstance petInstance) {
        super(prPlayer, abilityRegistry);
        this.petInstance = petInstance;
    }


    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleApply(@NotNull AbilitiesHandler<T, C, PetAbilityExecution> handler, @NotNull C context) {
        ((PetAbilitiesHandler<T, C>) handler).getAppliedAbilities(prPlayer.getPlayerId())
                .forEach(handler::unHandleAll);
        handler.handle(new PetAbilityExecution(context, petInstance));
    }

    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleUnApply(@NotNull AbilitiesHandler<T, C, PetAbilityExecution> handler) {
        final Map<PetAbilityExecution, List<T>> entries = Map.copyOf(
                ((PetAbilitiesHandler<T, C>) handler).getAppliedAbilities(prPlayer.getPlayerId())
        );
        entries.forEach(handler::unHandleAll);
    }

    public enum Source {
        PET,
        PET_SKIN
    }
}
