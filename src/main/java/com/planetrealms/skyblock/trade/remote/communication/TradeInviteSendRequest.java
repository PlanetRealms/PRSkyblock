package com.planetrealms.skyblock.trade.remote.communication;

import com.planetrealms.protocol.trade.ProtocolPlayerTradeInfo;
import com.planetrealms.skyblock.player.remote.communication.PlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Backend request issued when a player sends a request to a remote player.
 * The receiver must confirm handling so the remote server about the invite.
 */
@Getter
@NotNullByDefault
public class TradeInviteSendRequest extends PlayerRequest<Boolean> {
    private final ProtocolPlayerTradeInfo sourceInfo;

    public TradeInviteSendRequest(UUID playerId, ProtocolPlayerTradeInfo sourceInfo) {
        super(playerId);
        this.sourceInfo = sourceInfo;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
