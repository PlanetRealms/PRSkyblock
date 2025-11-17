package gg.mylittleplanet.skyblock.ability.impl.hold;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityApplier;
import gg.mylittleplanet.skyblock.ability.AbilityRegistry;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class HoldAbilityApplier extends AbilityApplier<HoldAbilityExecution, String> {
    private final @NotNull HoldAbility holdAbility;

    public HoldAbilityApplier(@NotNull MLPPlayer mlpPlayer,
                              @NotNull AbilityRegistry<HoldAbilityExecution> abilityRegistry,
                              @NotNull HoldAbility holdAbility) {
        super(mlpPlayer, abilityRegistry);
        this.holdAbility = holdAbility;
    }

    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleApply(@NotNull AbilitiesHandler<T, C, HoldAbilityExecution> handler, @NotNull C context) {
        ((HoldAbilitiesHandler<T, C>) handler).getAppliedAbilities(mlpPlayer.getPlayerId())
                .forEach(handler::unHandleAll);
        handler.handle(new HoldAbilityExecution(context, mlpPlayer, holdAbility));
    }

    @Override
    public <T extends Ability, C extends AbilityExecutionContext<T>>
    void handleUnApply(@NotNull AbilitiesHandler<T, C, HoldAbilityExecution> handler) {
        final Map<HoldAbilityExecution, List<T>> entries = Map.copyOf(
                ((HoldAbilitiesHandler<T, C>) handler).getAppliedAbilities(mlpPlayer.getPlayerId())
        );
        entries.forEach(handler::unHandleAll);
    }
}
