package gg.mylittleplanet.skyblock.item.db.task;

import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Representing an item that has been flagged for potential forgery or duplication.
 */
public record FlaggedItem(@NotNull UUID playerUuid, int slot, @NotNull ObjectId itemId, @NotNull FlagReason reason) {

    public enum FlagReason {
        /**
         * The item was found in multiple locations across the server, which should be impossible for a legitimate item.
         */
        DUPLICATE,
        /**
         * The item has been blacklisted on the server, meaning it should be removed on sight regardless of other factors.
         * This is a last-resort measure for items that are either too broken to fix or being actively exploited in a way that threatens server stability.
         */
        BLACKLISTED,
        /**
         * The item was found in the game and has all the tracking metadata, but it couldn't be found in the database.
         * This could be a sign of a forged item, or it could be a database consistency issue. In either case, we flag it
         */
        NOT_FOUND_ON_DB,
        /**
         * The item was marked as DESTROYED in the database but still exists in the game.
         * This is a strong signal of forgery, since players have no way to change an item's status once it's created - if it's DESTROYED, it should be gone.
         */
        GHOST
    }
}
