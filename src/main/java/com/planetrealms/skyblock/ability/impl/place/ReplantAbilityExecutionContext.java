package com.planetrealms.skyblock.ability.impl.place;

import com.planetrealms.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class ReplantAbilityExecutionContext extends PlayerAbilityExecutionContext<ReplantAbility> {
    private final @NotNull Block block;

    public ReplantAbilityExecutionContext(@NotNull PRPlayer player, @NotNull Block block) {
        super(ReplantAbility.class, player);
        this.block = block;
    }
}
