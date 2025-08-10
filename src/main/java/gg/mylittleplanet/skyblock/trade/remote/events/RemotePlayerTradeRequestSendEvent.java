package gg.mylittleplanet.skyblock.trade.remote.events;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sends a request to a remote player.
 * This event is used to notify the remote server about the invite.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeRequestSendEvent extends RemoteEvent {
    private final @NotNull PlayerTradeInfo sourceInfo;
    private final @NotNull UUID targetPlayerId;
}
