package com.planetrealms.skyblock.player.lost_items;

import com.google.gson.annotations.JsonAdapter;
import com.planetrealms.toolkit.json.adapter.ItemStackAdapter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Date;

public record LostItem(
        @JsonAdapter(ItemStackAdapter.class) @NotNull ItemStack itemStack,
        @NotNull Date expiresAt
) {

    public boolean isExpired() {
        return expiresAt.getTime() < System.currentTimeMillis();
    }
}
