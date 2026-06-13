package com.planetrealms.skyblock.ability.impl.hold;

import com.planetrealms.skyblock.ability.execution.AbilityExecution;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class HoldAbilityExecution extends AbilityExecution {
    private final @NotNull PRPlayer player;
    private final @NotNull HoldAbility holdAbility;

    public HoldAbilityExecution(@NotNull AbilityExecutionContext<?> context,
                                @NotNull PRPlayer player,
                                @NotNull HoldAbility holdAbility) {
        super(context);
        this.player = player;
        this.holdAbility = holdAbility;
    }
}
