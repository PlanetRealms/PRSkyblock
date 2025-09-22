package gg.mylittleplanet.skyblock.player.lost_items;

import com.google.gson.annotations.JsonAdapter;
import gg.mylittleplanet.toolkit.json.adapter.ItemStackAdapter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record LostItem(
        @JsonAdapter(ItemStackAdapter.class) @NotNull ItemStack itemStack,
        long expiration
) {

    public boolean isExpired() {
        return expiration < System.currentTimeMillis();
    }
}
