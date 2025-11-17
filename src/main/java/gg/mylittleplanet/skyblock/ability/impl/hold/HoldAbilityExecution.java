package gg.mylittleplanet.skyblock.ability.impl.hold;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecution;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class HoldAbilityExecution extends AbilityExecution {
    private final @NotNull MLPPlayer player;
    private final @NotNull HoldAbility holdAbility;

    public HoldAbilityExecution(@NotNull AbilityExecutionContext<?> context,
                                @NotNull MLPPlayer player,
                                @NotNull HoldAbility holdAbility) {
        super(context);
        this.player = player;
        this.holdAbility = holdAbility;
    }
}
