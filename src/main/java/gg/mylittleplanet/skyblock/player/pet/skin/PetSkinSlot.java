package gg.mylittleplanet.skyblock.player.pet.skin;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public enum PetSkinSlot {
    HEAD("skin_head", EquipmentSlot.HEAD),
    TORSO("skin_torso", EquipmentSlot.CHEST),
    LEGS("skin_legs", EquipmentSlot.LEGS),
    SHOES("skin_shoes", EquipmentSlot.FEET),
    ACCESSORY("skin_accessory", EquipmentSlot.OFF_HAND); // Using OFF_HAND as a generic slot for accessories

    private final @NotNull String boneName;
    private final @NotNull EquipmentSlot equipmentSlot;
}
