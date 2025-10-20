package gg.mylittleplanet.skyblock.proxy.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.proxy.event.ProxyPlayerNetworkJoinEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(ProxyPlayerNetworkJoinEvent.class)
public class ProxyPlayerNetworkJoinListener implements EventSubscriber<ProxyPlayerNetworkJoinEvent> {

    @Override
    public void onEvent(@NotNull ProxyPlayerNetworkJoinEvent event) {
        Bukkit.broadcastMessage("Player joining network: " + event.getPlayerId());
    }
}
