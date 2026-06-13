package com.planetrealms.skyblock.ability.execution.impl;

import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.skyblock.ability.execution.AbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlayerAbilityExecutionContext<T extends Ability> extends AbilityExecutionContext<T> {
    private final @NotNull PRPlayer player;

    public PlayerAbilityExecutionContext(@NotNull Class<T> abilityClass, @NotNull PRPlayer player) {
        super(abilityClass);
        this.player = player;
    }
}
