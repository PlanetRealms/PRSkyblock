package gg.mylittleplanet.skyblock.player.pet.skin.slot;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
public enum PetSkinSlot {
    HEAD(List.of("skin_head"), "Head"),
    TORSO(List.of("skin_torso", "skin_arm1", "skin_arm2"), "Torso"),
    LEGS(List.of("skin_leg_crotch", "skin_leg1", "skin_leg2"), "Legs"),
    SHOES(List.of("skin_shoe1", "skin_shoe2"), "Shoes");

    private final @NotNull List<String> boneNames;
    private final @NotNull String displayName;
    private final int index = this.ordinal();
}
