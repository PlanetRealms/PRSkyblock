package gg.mylittleplanet.skyblock.player.inventory;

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

    public static @NotNull PlayerInventorySnapshot takeSnapshot(@NotNull Player player) {
        final PlayerInventory playerInventory = player.getInventory();

        // Defensive copy to ensure immutability
        final @Nullable ItemStack[] contentsCopy = new ItemStack[playerInventory.getSize()];
        for (int i = 0; i < playerInventory.getSize(); i++) {
            final ItemStack item = playerInventory.getItem(i);
            contentsCopy[i] = (item != null) ? item.clone() : null;
        }
        
        return new PlayerInventorySnapshot(
                player.getUniqueId(),
                Collections.unmodifiableList(Arrays.asList(contentsCopy)),
                new Date()
        );
    }
}
