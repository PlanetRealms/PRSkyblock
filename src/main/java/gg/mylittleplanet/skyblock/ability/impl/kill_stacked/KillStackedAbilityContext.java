package gg.mylittleplanet.skyblock.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.ability.BaseAbilityContext;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.StackableMobKillEvent;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class KillStackedAbilityContext extends BaseAbilityContext<KillStackedAbility> {
    private final @NotNull StackableMobKillEvent event;
    private int mobsToKill;

    public KillStackedAbilityContext(@NotNull StackableMobKillEvent event) {
        super(KillStackedAbility.class);
        this.event = event;
    }
}
