package gg.mylittleplanet.skyblock.item.db;

import gg.mylittleplanet.morphia.annotations.Entity;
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