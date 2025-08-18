package gg.mylittleplanet.skyblock.trade.remote.events;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player accepts the trade.
 * This event is used to notify the remote server.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeSetAcceptEvent extends RemoteEvent {
    private final @NotNull UUID targetPlayerId;
    private final boolean accepted;
}
