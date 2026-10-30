package com.planetrealms.skyblock.booster.remote.event;

import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Announces removal of a global booster so other servers can synchronize their caches.
 */
@Getter
@RequiredArgsConstructor
public class RemoteGlobalBoosterRemoveEvent extends RemoteEvent {
    private final @NotNull UUID boosterId;
}
