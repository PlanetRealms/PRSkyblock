package gg.mylittleplanet.skyblock.player.pet.skin.slot;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public enum PetSkinSlot {
    HEAD("skin_head", EquipmentSlot.HEAD, "Head"),
    TORSO("skin_torso", EquipmentSlot.CHEST, "Torso"),
    LEGS("skin_legs", EquipmentSlot.LEGS, "Legs"),
    SHOES("skin_shoes", EquipmentSlot.FEET, "Shoes"),;

    private final @NotNull String boneName;
    private final @NotNull EquipmentSlot equipmentSlot;
    private final @NotNull String displayName;
    private final int index = this.ordinal();
}
