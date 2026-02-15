package gg.mylittleplanet.skyblock.item.db;

import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;

import java.util.Date;

public record TrackedItemData(@NotNull ObjectId id, long sequenceNumber) {

    public @NotNull Date timeCreated() {
        return id.getDate();
    }
}