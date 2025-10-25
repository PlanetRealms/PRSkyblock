package gg.mylittleplanet.skyblock.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public enum PlayerAttribute {
    FISH_TIME(0);

    private final @NotNull Number defaultValue;

    public enum Operation {
        ADD_NUMBER,
        ADD_MULTIPLIER
    }
}
