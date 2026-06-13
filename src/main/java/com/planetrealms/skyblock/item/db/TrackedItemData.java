package com.planetrealms.skyblock.item.db;

import com.planetrealms.morphia.annotations.Entity;
import lombok.*;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;

@Entity
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor
@Getter
@ToString
public final class TrackedItemData {
    private @NotNull ObjectId id;
    private long sequenceNumber;
}