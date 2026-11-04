package com.planetrealms.skyblock.server.remote.listener;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.server.remote.event.RemoteServerStartEvent;
import com.planetrealms.skyblock.server.remote.event.RemoteServerUpdateDataEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemoteServerStartEvent.class)
public class RemoteServerStartHandler implements NotificationHandler<RemoteServerStartEvent> {
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void handle(@NotNull RemoteServerStartEvent event) {
        this.remoteServerManager.add(event.getOriginInstanceId(), event.getServerData());

        final BiMap<UUID, RemotePlayerData> playerIdToNameMap = HashBiMap.create();
        Bukkit.getOnlinePlayers().forEach(player -> {
            final UUID playerId = player.getUniqueId();
            final @Nullable PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
            if (prPlayer == null) return;

            playerIdToNameMap.put(playerId, RemotePlayerData.of(prPlayer));
        });

        final Set<RemotePlanetData> planetDataSet = this.planetManager.getValues().stream()
                .map(RemotePlanetData::of)
                .collect(Collectors.toUnmodifiableSet());

        INSTANCE.getCommunicator().send(event.getOriginInstanceId(), new RemoteServerUpdateDataEvent(
                        ProtocolServerData.build(),
                        playerIdToNameMap,
                        planetDataSet,
                        this.tpRequestManager.getPendingRequests()
                ));
    }
}
