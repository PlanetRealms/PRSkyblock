package gg.mylittleplanet.skyblock.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public enum PlayerAttribute {
    FISH_TIME_MULTIPLIER(1d),
    // FIXME implement (should increase chance to catch better fish)
    FISH_LUCK_MULTIPLIER(1d),
    ADDITIONAL_LOOTING(0);

    private final @NotNull Number defaultValue;

    public enum Operation {
        ADD_NUMBER,
        ADD_MULTIPLIER
    }
}
