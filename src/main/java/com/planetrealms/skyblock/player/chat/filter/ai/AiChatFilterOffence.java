package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import com.planetrealms.morphia.annotations.IndexOptions;
import com.planetrealms.morphia.annotations.Indexed;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class AiChatFilterOffence {

    @Id
    @Builder.Default
    private @NotNull ObjectId objectId = new ObjectId();

    @Indexed
    private @NotNull UUID playerId;

    private long timestamp;

    @Indexed(options = @IndexOptions(expireAfterSeconds = 0))
    private @NotNull Date expiresAt;
}
