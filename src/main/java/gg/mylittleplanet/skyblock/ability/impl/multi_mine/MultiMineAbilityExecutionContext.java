package gg.mylittleplanet.skyblock.ability.impl.multi_mine;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class MultiMineAbilityExecutionContext extends AbilityExecutionContext<MultiMineAbility> {
    private final @NotNull BlockBreakEvent event;
    private int timesBroken;

    public MultiMineAbilityExecutionContext(@NotNull BlockBreakEvent event) {
        super(MultiMineAbility.class);
        this.event = event;
    }
}
