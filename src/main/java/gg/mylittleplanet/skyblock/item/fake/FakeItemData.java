package gg.mylittleplanet.skyblock.item.fake;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

/**
 * Mutable wrapper around item data being modified in packets.
 * Now supports empty items and allows modifications to change material/amount.
 */
@Getter
public class FakeItemData {
    private int amount;
    private @NotNull Material material;
    private ItemMeta itemMeta;
    private final @NotNull ItemStack itemStack;
    private final @NotNull FakeItemLoreBuilder loreBuilder;
    private boolean dirty = false;

    public FakeItemData(@NotNull ItemStack itemStack) {
        this.itemStack = itemStack;
        this.amount = itemStack.getAmount();
        this.material = itemStack.getType();
        this.itemMeta = itemStack.getItemMeta();
        this.loreBuilder = new FakeItemLoreBuilder(itemMeta);
    }

    public void setAmount(int amount) {
        if (this.amount == amount) return;
        this.amount = amount;
        this.dirty = true;
    }

    public void setMaterial(@NotNull Material material) {
        if (this.material == material) return;
        this.material = material;
    }

    public void setItemMeta(ItemMeta itemMeta) {
        this.itemMeta = itemMeta;
        this.dirty = true;
    }

    public boolean isValid() {
        return itemMeta != null;
    }

    public void applyChanges(@NotNull ItemStack itemStack) {
        if (!dirty) {
            System.out.println("APPLY CHANGES BUT NOT DIRTY");
            return;
        }
        itemStack.setType(material);
        itemStack.setAmount(amount);
        itemStack.setItemMeta(itemMeta);
        System.out.println("APPLY CHANGES: " + material + " x" + amount);
    }
}