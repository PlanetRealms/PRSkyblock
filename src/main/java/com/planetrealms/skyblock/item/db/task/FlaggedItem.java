package com.planetrealms.skyblock.item.db.task;

import com.planetrealms.skyblock.item.db.flagged.FlagReason;
import org.bson.types.ObjectId;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Representing an item that has been flagged for potential forgery or duplication.
 */
record FlaggedItem(@NotNull UUID playerUuid, int slot, @NotNull ObjectId itemId, @NotNull ItemStack itemStack, @NotNull FlagReason reason) {
}
