package gg.mylittleplanet.skyblock.player.deferred_messages;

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
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity(value = "players.deferred_messages", useDiscriminator = false)
@NoArgsConstructor(access = AccessLevel.PUBLIC) // No-args constructor for Morphia
@AllArgsConstructor
@Getter
public final class DeferredMessage {
    @Id
    private @NotNull ObjectId objectId;
    @Indexed
    private @NotNull UUID playerId;
    private @NotNull String message;
    private @Nullable String sound;
    private @Nullable List<@NotNull String> actions;

    // TTL index with variable expiration - MongoDB deletes when current time >= expiresAt
    @Indexed(options = @IndexOptions(expireAfterSeconds = 0))
    private @Nullable Date expiresAt;

    private @NotNull String type;
    private @NotNull Map<@NotNull String, @Nullable String> metadata;

    public DeferredMessage(@NotNull ObjectId objectId,
                           @NotNull UUID playerId,
                           @NotNull String message,
                           @Nullable String sound,
                           @Nullable Date expiresAt,
                           @NotNull String type,
                           @NotNull Map<@NotNull String, @Nullable String> metadata) { // compatibility constructor
        this(objectId, playerId, message, sound, null, expiresAt, type, metadata);
    }
}
