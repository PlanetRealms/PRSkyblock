package com.planetrealms.skyblock.trade.remote.event;

import com.planetrealms.protocol.trade.ProtocolPlayerTradeInfo;
import com.planetrealms.skyblock.player.remote.event.ForwardPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Event triggered when a player sends a request to a remote player.
 * This event is used to notify the remote server about the invite.
 */
@Getter
@NotNullByDefault
public class ForwardPlayerTradeRequestSendEvent extends ForwardPlayerEvent<Boolean> {
    private final ProtocolPlayerTradeInfo sourceInfo;

    public ForwardPlayerTradeRequestSendEvent(UUID playerId, ProtocolPlayerTradeInfo sourceInfo) {
        super(playerId);
        this.sourceInfo = sourceInfo;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
