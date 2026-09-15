package com.planetrealms.skyblock.item.db;

/**
 * Represents the lifecycle status of a tracked item.
 */
public enum TrackedItemStatus {
    /**
     * item is legitimate and currently in circulation
     */
    ACTIVE,
    /**
     * item has been marked for removal (e.g., after a refund)
     */
    BLACKLISTED,
    /**
     * item was removed from the game by the anti-dupe scanner
     */
    DESTROYED,
}