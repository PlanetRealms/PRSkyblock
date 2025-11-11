package gg.mylittleplanet.skyblock.ability.impl.multi_mine;

import gg.mylittleplanet.skyblock.ability.BaseAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class MultiMineAbilityContext extends BaseAbilityContext<MultiMineAbility> {
    private final @NotNull BlockBreakEvent event;
    private int timesBroken;

    public MultiMineAbilityContext(@NotNull BlockBreakEvent event) {
        super(MultiMineAbility.class);
        this.event = event;
    }
}
