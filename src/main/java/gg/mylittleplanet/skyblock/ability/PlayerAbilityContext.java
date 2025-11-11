package gg.mylittleplanet.skyblock.ability;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlayerAbilityContext<T extends Ability> extends AbilityContext<T> {
    private final @NotNull MLPPlayer player;

    public PlayerAbilityContext(@NotNull Class<T> abilityClass, @NotNull MLPPlayer player) {
        super(abilityClass);
        this.player = player;
    }
}
