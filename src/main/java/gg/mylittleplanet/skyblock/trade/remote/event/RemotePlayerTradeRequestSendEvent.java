package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.protocol.trade.ProtocolPlayerTradeInfo;
import gg.mylittleplanet.toolkit.message_queue.RemoteEvent;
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
    private final @NotNull ProtocolPlayerTradeInfo sourceInfo;
    private final @NotNull UUID targetPlayerId;
}
