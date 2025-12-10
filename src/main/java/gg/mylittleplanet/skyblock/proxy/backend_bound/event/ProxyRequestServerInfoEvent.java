package gg.mylittleplanet.skyblock.proxy.backend_bound.event;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.proxy.ProxyEvent;

/**
 * This event is sent from the proxy to request information from all the online servers.
 */
@MLPProxyEvent("request_server_info")
public class ProxyRequestServerInfoEvent extends ProxyEvent {

}
