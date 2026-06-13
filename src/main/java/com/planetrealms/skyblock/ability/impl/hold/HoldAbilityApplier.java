package com.planetrealms.skyblock.ability.impl.hold;

import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.skyblock.ability.AbilityApplier;
import com.planetrealms.skyblock.ability.AbilityRegistry;
import com.planetrealms.skyblock.ability.execution.AbilitiesHandler;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class HoldAbilityApplier extends AbilityApplier<HoldAbilityExecution, String> {
    private final @NotNull HoldAbility holdAbility;

    public HoldAbilityApplier(@NotNull PRPlayer PRPlayer,
                              @NotNull AbilityRegistry<HoldAbilityExecution> abilityRegistry,
                              @NotNull HoldAbility holdAbility) {
        super(PRPlayer, abilityRegistry);
        this.holdAbility = holdAbility;
    }

    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleApply(@NotNull AbilitiesHandler<T, C, HoldAbilityExecution> handler, @NotNull C context) {
        ((HoldAbilitiesHandler<T, C>) handler).getAppliedAbilities(PRPlayer.getPlayerId())
                .forEach(handler::unHandleAll);
        handler.handle(new HoldAbilityExecution(context, PRPlayer, holdAbility));
    }

    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleUnApply(@NotNull AbilitiesHandler<T, C, HoldAbilityExecution> handler) {
        final Map<HoldAbilityExecution, List<T>> entries = Map.copyOf(
                ((HoldAbilitiesHandler<T, C>) handler).getAppliedAbilities(PRPlayer.getPlayerId())
        );
        entries.forEach(handler::unHandleAll);
    }
}
