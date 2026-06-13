package com.planetrealms.skyblock.ability.impl.kill_stacked;

import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.planet.mobs.event.StackableMobKillEvent;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class KillStackedAbilityExecutionContext extends AbilityExecutionContext<KillStackedAbility> {
    private final @NotNull StackableMobKillEvent event;
    private int mobsToKill;

    public KillStackedAbilityExecutionContext(@NotNull StackableMobKillEvent event) {
        super(KillStackedAbility.class);
        this.event = event;
    }
}
