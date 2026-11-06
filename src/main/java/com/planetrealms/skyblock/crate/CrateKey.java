package com.planetrealms.skyblock.crate;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
@UtilityClass
public class CrateKey {
    public ItemStack create(CrateConfig crate, int amount) {
        return crate.getKeyItem().builder()
                .pdcKey(PDC.CRATE_ID, crate.getId())
                .amount(amount)
                .build();
    }

    public boolean matches(@Nullable ItemStack item, String crateId) {
        return item != null && !item.isEmpty() && item.hasItemMeta()
                && crateId.equals(PDC.CRATE_ID.getString(item.getItemMeta()));
    }

    public int count(Player player, String crateId) {
        int count = 0;
        for (final ItemStack item : player.getInventory().getStorageContents())
            if (CrateKey.matches(item, crateId))
                count += item.getAmount();
        return count;
    }

    public boolean consume(Player player, String crateId, int amount) {
        if (amount < 1 || CrateKey.count(player, crateId) < amount)
            return false;

        final ItemStack[] storage = player.getInventory().getStorageContents();
        int remaining = amount;
        for (int i = 0; i < storage.length && remaining > 0; i++) {
            final ItemStack stack = storage[i];
            if (!CrateKey.matches(stack, crateId))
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

    @Getter
    @RequiredArgsConstructor
    private enum PDC implements IPDCKey {
        CRATE_ID("crate_key");

        private final JavaPlugin instance = PRSkyblock.INSTANCE;
        private final String key;
        private final PersistentDataType<?, ?> type = PersistentDataType.STRING;
    }
}
