package com.planetrealms.skyblock.booster.remote.event;

import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Announces that a global booster has been added, so other servers can synchronize it.
 */
@Getter
@RequiredArgsConstructor
public class RemoteGlobalBoosterAddEvent extends RemoteEvent {
    private final @NotNull Booster booster;
}
