package com.planetrealms.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

/** An RPC to mutate player variables on the server that owns the player's data. */
@Getter
@NotNullByDefault
public class RemotePlayerVariableModifyEvent extends RemotePlayerRPCEvent<Boolean> {
    private final String key;
    private final @Nullable String value;

    public RemotePlayerVariableModifyEvent(UUID playerId, String key, @Nullable String value) {
        super(playerId);
        this.key = key;
        this.value = value;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
