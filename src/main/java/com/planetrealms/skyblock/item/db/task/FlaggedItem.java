package com.planetrealms.skyblock.item.db.task;

import com.planetrealms.skyblock.item.db.flagged.FlagReason;
import org.bson.types.ObjectId;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Representing an item that has been flagged for potential forgery or duplication.
 */
@NotNullByDefault
record FlaggedItem(UUID playerId, int slot, ObjectId itemId, ItemStack itemStack, FlagReason reason) {
}
