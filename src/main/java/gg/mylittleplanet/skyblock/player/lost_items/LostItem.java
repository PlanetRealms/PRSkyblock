package gg.mylittleplanet.skyblock.player.lost_items;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record LostItem(@NotNull ItemStack itemStack, long expiration) {

    public boolean isExpired() {
        return expiration < System.currentTimeMillis();
    }
}
