package gg.mylittleplanet.skyblock.item.db.task;

import org.bson.types.ObjectId;

import java.util.UUID;

public record FlaggedItem(UUID playerUuid, int slot, ObjectId itemId, String reason) {}
