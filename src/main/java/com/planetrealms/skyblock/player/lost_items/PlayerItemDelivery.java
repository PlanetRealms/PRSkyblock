package com.planetrealms.skyblock.player.lost_items;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * Universal item delivery: fill the online inventory and route anything that
 * cannot fit to the existing persistent /lostitems claim inventory.
 */
@NotNullByDefault
@UtilityClass
public class PlayerItemDelivery {

    /**
     * Persists items that must be held in /lostitems, rather than attempting
     * inventory delivery (e.g. an offline trade refund already in progress).
     */
    public void storeLostItems(PRPlayer recipient, Collection<@Nullable ItemStack> items) {
        if (items.isEmpty())
            return;

        final List<ItemStack> copies = items.stream()
                .filter(item -> item != null && !item.isEmpty())
                .map(ItemStack::clone)
                .toList();
        if (!copies.isEmpty())
            recipient.addLostItems(copies);
    }

    public void deliver(PRPlayer recipient, Collection<@Nullable ItemStack> items) {
        if (items.isEmpty())
            return;

        final List<ItemStack> copies = items.stream()
                .filter(item -> item != null && !item.isEmpty())
                .map(ItemStack::clone)
                .toList();
        if (copies.isEmpty())
            return;

        final Player player = recipient.getOnlinePlayer();
        if (player == null) {
            recipient.addLostItems(copies);
            return;
        }

        final var overflow = player.getInventory().addItem(copies.toArray(ItemStack[]::new));
        if (!overflow.isEmpty())
            recipient.addLostItems(overflow.values());
    }
}
