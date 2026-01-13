package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.server.proxy.ProxyEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * This represents an event sent from backend to broadcast a message to all players.
 */
@RequiredArgsConstructor
@MLPProxyEvent("broadcast")
@Getter
public class UpstreamPlayerBroadcastEvent extends ProxyEvent {
    private final String message;
}
