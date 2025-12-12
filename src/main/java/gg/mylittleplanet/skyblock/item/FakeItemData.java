package gg.mylittleplanet.skyblock.item;

import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

public record FakeItemData(int amount, @NotNull Material material, @NotNull ItemMeta itemMeta) {
}
