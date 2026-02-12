package gg.mylittleplanet.skyblock.player.deferred_messages;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

@Entity(value = "players.deferred_messages", useDiscriminator = false)
@NoArgsConstructor(access = AccessLevel.PUBLIC) // No-args constructor for Morphia
@AllArgsConstructor
@Getter
// FIXME implement built in TTL index with variable expiration - MongoDB deletes when current time >= expiration
public final class DeferredMessage {
    @Id
    private @NotNull ObjectId objectId;
    private @NotNull UUID playerId;
    private @NotNull String message;
    private @Nullable String sound;
    private long expiration; // Timestamp in milliseconds

    private @NotNull String type;
    private @NotNull Map<@NotNull String, @Nullable String> metadata;
}
