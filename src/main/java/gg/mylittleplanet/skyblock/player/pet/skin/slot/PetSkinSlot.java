package gg.mylittleplanet.skyblock.player.pet.skin.slot;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public enum PetSkinSlot {
    HEAD("skin_head", "Head"),
    TORSO("skin_torso", "Torso"),
    LEGS("skin_legs", "Legs"),
    SHOES("skin_shoes", "Shoes"),;

    private final @NotNull String boneName;
    private final @NotNull String displayName;
    private final int index = this.ordinal();
}
