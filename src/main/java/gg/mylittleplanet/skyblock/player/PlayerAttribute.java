package gg.mylittleplanet.skyblock.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public enum PlayerAttribute {
    FISH_TIME_MULTIPLIER(1d),
    // FIXME implement (should increase chance to catch better fish)
    //   can just become additional luck ench
    FISH_LUCK_MULTIPLIER(1d),
    ADDITIONAL_LOOTING(0),
    CROP_TIME_BONUS(0d),
    MOMENTUM_TIME_MULTIPLIER(1d);

    private final @NotNull Number defaultValue;

    public enum Operation {
        ADD_NUMBER,
        ADD_MULTIPLIER
    }
}
