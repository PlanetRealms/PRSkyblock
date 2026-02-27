package gg.mylittleplanet.skyblock.item.db;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.morphia.annotations.IndexOptions;
import gg.mylittleplanet.morphia.annotations.Indexed;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Date;
import java.util.UUID;

@Entity(value = "items.tracked", useDiscriminator = false)
@AllArgsConstructor
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class TrackedItem {

    /** Mongo-native ObjectId - primary key and sole field used for dupe checks */
    @Id
    private @NotNull ObjectId id;

    /** Player-facing serial number. Unique constraint for data integrity, not security */
    @Indexed(options = @IndexOptions(unique = true))
    private long sequenceNumber;

    /** Custom item type identifier, e.g. "hyperion", "terminator" */
    @Indexed
    private @NotNull String itemId;

    /** The player who originally received this item (Bukkit player UUID) */
    private @Nullable UUID originalOwnerId;

    /** Current lifecycle status */
    private @NotNull TrackedItemStatus status;

    /**
     * Derives the creation timestamp from the ObjectId.
     * ObjectId's first 4 bytes encode the unix timestamp at second precision,
     * so we don't need a separate createdAt field.
     */
    public @NotNull Date getCreatedAt() {
        return id.getDate();
    }
}
