package gg.mylittleplanet.skyblock.server.remote.listener;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerUpdateDataEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemoteServerStartEvent.class)
public class RemoteServerStartListener implements SkyblockRemoteEventSubscriber<RemoteServerStartEvent> {
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void onEventInternal(@NotNull RemoteServerStartEvent event) {
        this.remoteServerManager.add(event.getOriginServerId(), event.getServerData());

        final BiMap<UUID, RemotePlayerData> playerIdToNameMap = HashBiMap.create();
        Bukkit.getOnlinePlayers().forEach(player -> {
            final UUID playerId = player.getUniqueId();
            final @Nullable MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
            if (mlpPlayer == null) return;

            playerIdToNameMap.put(playerId, RemotePlayerData.of(mlpPlayer));
        });

        final Set<RemotePlanetData> planetDataSet = this.planetManager.getValues().stream()
                .map(RemotePlanetData::of)
                .collect(Collectors.toUnmodifiableSet());

        INSTANCE.getRemoteEventBus().postToServer(
                new RemoteServerUpdateDataEvent(
                        ProtocolServerData.build(),
                        playerIdToNameMap,
                        planetDataSet,
                        this.tpRequestManager.getPendingRequests()
                ),
                event.getOriginServerId()
        );
    }
}
