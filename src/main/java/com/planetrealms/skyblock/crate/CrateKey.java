package com.planetrealms.skyblock.crate;

import com.planetrealms.skyblock.crate.config.CrateConfig;
import lombok.experimental.UtilityClass;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
@UtilityClass
public class CrateKey {
    private static final NamespacedKey KEY = new NamespacedKey(INSTANCE, "crate_key");

    public ItemStack create(CrateConfig crate, int amount) {
        final ItemStack item = crate.getKeyItem().builder().build();
        item.setAmount(amount);
        item.editMeta(meta -> meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, crate.getId()));
        return item;
    }

    public boolean matches(@Nullable ItemStack item, String crateId) {
        return item != null && !item.isEmpty() && item.hasItemMeta()
                && crateId.equals(item.getItemMeta().getPersistentDataContainer().get(KEY, PersistentDataType.STRING));
    }

    public int count(Player player, String crateId) {
        int count = 0;
        for (final ItemStack item : player.getInventory().getStorageContents())
            if (matches(item, crateId))
                count += item.getAmount();
        return count;
    }

    public boolean consume(Player player, String crateId, int amount) {
        if (amount < 1 || count(player, crateId) < amount)
            return false;

        final ItemStack[] storage = player.getInventory().getStorageContents();
        int remaining = amount;
        for (int i = 0; i < storage.length && remaining > 0; i++) {
            final ItemStack stack = storage[i];
            if (!matches(stack, crateId))
                continue;

            final int taken = Math.min(stack.getAmount(), remaining);
            remaining -= taken;
            if (taken == stack.getAmount()) {
                storage[i] = null;
            } else {
                final ItemStack updated = stack.clone();
                updated.setAmount(updated.getAmount() - taken);
                storage[i] = updated;
            }
        }

        player.getInventory().setStorageContents(storage);
        return true;
    }
}
