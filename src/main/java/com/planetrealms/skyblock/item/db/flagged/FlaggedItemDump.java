package com.planetrealms.skyblock.item.db.flagged;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import com.planetrealms.morphia.annotations.Indexed;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.UUID;

@Entity(value = "items.flagged_dumps", useDiscriminator = false)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FlaggedItemDump {
    @Id
    private @NotNull ObjectId id = new ObjectId();

    @Indexed
    private ObjectId trackedItemId;

    @Indexed
    private UUID playerId;

    private int slot;
    private FlagReason reason;
    private ItemStack itemStack;
    private final Date removedAt = new Date();

    public FlaggedItemDump(@NotNull ObjectId trackedItemId, 
                           @NotNull UUID playerId, 
                           int slot, 
                           @NotNull FlagReason reason, 
                           @NotNull ItemStack itemStack) {
        this.trackedItemId = trackedItemId;
        this.playerId = playerId;
        this.slot = slot;
        this.reason = reason;
        this.itemStack = itemStack;
    }
}
