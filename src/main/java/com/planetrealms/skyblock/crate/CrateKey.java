package com.planetrealms.skyblock.crate;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
@UtilityClass
public class CrateKey {
    public ItemStack create(CrateConfig crate, int amount) {
        return crate.keyItem().builder()
                .pdcKey(PDC.INSTANCE, crate.id())
                .amount(amount)
                .build();
    }

    public boolean matches(@Nullable ItemMeta meta, String crateId) {
        return meta != null && crateId.equals(PDC.INSTANCE.getString(meta));
    }

    public int count(Player player, String crateId) {
        int count = 0;
        for (final ItemStack item : player.getInventory().getStorageContents()) {
            if (item == null || item.isEmpty())
                continue;

            final ItemMeta meta = item.getItemMeta();
            if (CrateKey.matches(meta, crateId))
                count += item.getAmount();
        }
        return count;
    }

    public boolean consume(Player player, String crateId, int amount) {
        if (amount < 1)
            return false;

        final @Nullable ItemStack[] storage = player.getInventory().getStorageContents();
        final int[] matchingSlots = new int[storage.length];
        int matched = 0;
        int available = 0;

        for (int i = 0; i < storage.length; i++) {
            final ItemStack item = storage[i];
            if (item == null || item.isEmpty())
                continue;

            final ItemMeta meta = item.getItemMeta();
            if (!CrateKey.matches(meta, crateId))
                continue;

            matchingSlots[matched++] = i;
            available += item.getAmount();
            if (available >= amount)
                break;
        }

        if (available < amount)
            return false;

        int remaining = amount;
        for (int i = 0; i < matched && remaining > 0; i++) {
            final int slot = matchingSlots[i];
            final ItemStack stack = storage[slot];
            if (stack == null || stack.isEmpty())
                continue;
            
            final int taken = Math.min(stack.getAmount(), remaining);
            remaining -= taken;

            if (taken == stack.getAmount()) {
                storage[slot] = null;
            } else {
                final ItemStack updated = stack.clone();
                updated.setAmount(stack.getAmount() - taken);
                storage[slot] = updated;
            }
        }

        player.getInventory().setStorageContents(storage);
        return true;
    }

    @Getter
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    private class PDC implements IPDCKey {
        public static final PDC INSTANCE = new PDC();

        private final JavaPlugin instance = PRSkyblock.INSTANCE;
        private final String key = "crate_key";
        private final PersistentDataType<?, ?> type = PersistentDataType.STRING;
    }
}
