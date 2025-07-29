package gg.mylittleplanet.skyblock.planet.bin;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record BinnedItem(@NotNull ItemStack itemStack, long expiration) {

    public boolean isExpired() {
        return expiration < System.currentTimeMillis();
    }
}
