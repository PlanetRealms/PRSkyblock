package gg.mylittleplanet.skyblock.ability.execution.impl;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlayerAbilityExecutionContext<T extends Ability> extends AbilityExecutionContext<T> {
    private final @NotNull MLPPlayer player;

    public PlayerAbilityExecutionContext(@NotNull Class<T> abilityClass, @NotNull MLPPlayer player) {
        super(abilityClass);
        this.player = player;
    }
}
