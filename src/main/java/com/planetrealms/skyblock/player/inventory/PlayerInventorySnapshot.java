package com.planetrealms.skyblock.player.inventory;

import com.planetrealms.skyblock.item.db.ItemTracker;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;

/**
 * Immutable snapshot of a player's inventory and armor contents.
 */
public record PlayerInventorySnapshot(@NotNull UUID playerId,
                                      @Unmodifiable @NotNull List<@Nullable ItemStack> contents,
                                      @NotNull Date createdAt) {

    public static @NotNull PlayerInventorySnapshot takeSnapshot(@NotNull Player player, @NotNull ItemTracker itemTracker) {
        final PlayerInventory playerInventory = player.getInventory();

        final @Nullable ItemStack[] contentsCopy = new ItemStack[playerInventory.getSize()];
        for (int i = 0; i < playerInventory.getSize(); i++) {
            final ItemStack item = playerInventory.getItem(i);
            if (item != null && itemTracker.readTrackedItemData(item) != null)
                contentsCopy[i] = item.clone();
        }

        return new PlayerInventorySnapshot(
                player.getUniqueId(),
                Collections.unmodifiableList(Arrays.asList(contentsCopy)),
                new Date()
        );
    }

    public boolean hasTrackedItems() {
        for (ItemStack item : contents)
            if (item != null) return true;
        return false;
    }
}
