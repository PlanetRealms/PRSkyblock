package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import com.planetrealms.morphia.annotations.IndexOptions;
import com.planetrealms.morphia.annotations.Indexed;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.UUID;

/**
 * One AI chat-filter offence. MongoDB removes the record automatically when its offence window expires.
 */
@Entity(value = "chat.ai_filter_offences", useDiscriminator = false)
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class AiChatFilterOffence {

    @Id
    private @NotNull ObjectId objectId;

    @Indexed
    private @NotNull UUID playerId;

    private long timestamp;

    @Indexed(options = @IndexOptions(expireAfterSeconds = 0))
    private @NotNull Date expiresAt;

    public AiChatFilterOffence(
            @NotNull final UUID playerId,
            final long timestamp,
            @NotNull final Date expiresAt
    ) {
        this.objectId = new ObjectId();
        this.playerId = playerId;
        this.timestamp = timestamp;
        this.expiresAt = expiresAt;
    }
}
