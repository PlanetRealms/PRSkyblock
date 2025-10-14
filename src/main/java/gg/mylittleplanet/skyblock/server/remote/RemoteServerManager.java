package gg.mylittleplanet.skyblock.server.remote;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemoteServerManager extends DataMapManager<String, RemoteServerData> {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public @NotNull Optional<@NotNull RemoteServerData> findHostModeServer(boolean includeLocal) {
        if (includeLocal && MLPConfig.CAN_HOST_PLANETS.get())
            return Optional.of(RemoteServerData.build());

        final List<RemoteServerData> available = new ArrayList<>(this.getValues()
                .stream()
                .filter(RemoteServerData::hostMode)
                .toList());
        if (available.isEmpty()) return Optional.empty();

        final Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = this.playerManager.getOnlinePlayers(false);
        available.sort(Comparator.comparingInt(serverData -> onlinePlayers.get(serverData.serverId()).size()));

        return Optional.of(available.getFirst());
    }
}
