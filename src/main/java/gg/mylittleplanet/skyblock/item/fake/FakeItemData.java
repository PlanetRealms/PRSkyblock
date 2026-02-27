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
    private final @NotNull ItemStack itemStack;
    @Getter(lazy = true)
    private final ItemMeta itemMeta = this.getItemMetaInternal();
    private final @NotNull FakeItemLoreBuilder loreBuilder;
    @Setter
    private boolean dirty = false;

    public FakeItemData(@NotNull ItemStack itemStack) {
        this.itemStack = itemStack;
        this.amount = itemStack.getAmount();
        this.material = itemStack.getType();
        this.loreBuilder = new FakeItemLoreBuilder(this);
    }
    
    private ItemMeta getItemMetaInternal() {
        return itemStack.getItemMeta();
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

    public boolean isValid() {
        return !material.isEmpty();
    }

    public void applyChanges(@NotNull ItemStack itemStack) {
        if (!dirty) {
            System.out.println("APPLY CHANGES BUT NOT DIRTY");
            return;
        }
        itemStack.setType(material);
        itemStack.setAmount(amount);
        itemStack.setItemMeta(this.getItemMeta());
        System.out.println("APPLY CHANGES: " + material + " x" + amount);
    }
}