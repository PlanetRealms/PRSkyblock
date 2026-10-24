package com.planetrealms.skyblock.trade.remote.event;

import com.planetrealms.protocol.trade.ProtocolPlayerTradeInfo;
import com.planetrealms.skyblock.remote.event.ForwardEvent;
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
public class ForwardPlayerTradeRequestSendEvent extends ForwardEvent {
    private final @NotNull ProtocolPlayerTradeInfo sourceInfo;
    private final @NotNull UUID targetPlayerId;
}
