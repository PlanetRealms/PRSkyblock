package com.planetrealms.skyblock.crate.config;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Grants a crate preview model as an actual item with its equipment and
 * attribute components, without relying on ItemsAdder commands.
 */
@NotNullByDefault
public record CrateItemReward(
        @Nullable EquipmentSlot equipSlot,
        @Nullable String equipmentModel,
        @Nullable Map<String, Double> attributes
) {

    public ItemStack create(CrateReward reward) {
        final ItemStack item = reward.getPreviewItem().builder().build();
        if (this.equipSlot == null && (this.attributes == null || this.attributes.isEmpty()))
            return item;

        item.editMeta(meta -> {
            if (this.equipSlot != null) {
                final var equippable = meta.getEquippable();
                equippable.setSlot(this.equipSlot);
                equippable.setSwappable(true);
                if (this.equipmentModel != null) {
                    final NamespacedKey model = NamespacedKey.fromString(this.equipmentModel);
                    if (model == null)
                        throw new IllegalArgumentException("Invalid crate equipment model: " + this.equipmentModel);
                    equippable.setModel(model);
                }
                meta.setEquippable(equippable);
            }

            if (this.attributes != null) {
                final EquipmentSlotGroup slot = this.equipSlot == null
                        ? EquipmentSlotGroup.MAINHAND
                        : this.equipSlot.getGroup();
                for (final Map.Entry<String, Double> entry : this.attributes.entrySet()) {
                    final Attribute attribute = Registry.ATTRIBUTE.getOrThrow(
                            NamespacedKey.minecraft(entry.getKey())
                    );
                    meta.addAttributeModifier(
                            attribute,
                            new AttributeModifier(
                                    new NamespacedKey(INSTANCE, "crate_" + reward.getId() + "_" + entry.getKey()),
                                    entry.getValue(),
                                    AttributeModifier.Operation.ADD_NUMBER,
                                    slot
                            )
                    );
                }
            }
        });
        return item;
    }
}
