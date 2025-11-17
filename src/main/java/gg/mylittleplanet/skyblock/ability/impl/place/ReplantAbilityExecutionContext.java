package gg.mylittleplanet.skyblock.ability.impl.place;

import gg.mylittleplanet.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class ReplantAbilityExecutionContext extends PlayerAbilityExecutionContext<ReplantAbility> {
    private final @NotNull Block block;

    public ReplantAbilityExecutionContext(@NotNull MLPPlayer player, @NotNull Block block) {
        super(ReplantAbility.class, player);
        this.block = block;
    }
}
