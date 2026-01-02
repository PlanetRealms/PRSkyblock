package gg.mylittleplanet.skyblock.server.remote;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemoteServerManager extends DataMapManager<String, RemoteServerData> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public @NotNull Optional<@NotNull RemoteServerData> findHostModeServer(boolean includeLocal) {
        if (includeLocal && INSTANCE.getServerType().isHostMode())
            return Optional.of(RemoteServerData.build());

        final Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = this.playerManager.getOnlinePlayers(false);
        return this.getValues()
                .stream()
                .filter(serverData -> serverData.serverType().isHostMode())
                .min(Comparator.comparingInt(serverData -> onlinePlayers.get(serverData.serverId()).size()));
    }

    public boolean isServerTypeAvailable(@NotNull RemoteServerType serverType) {
        if (INSTANCE.getServerType() == serverType) return true;

        return this.getValues()
                .stream()
                .anyMatch(serverData -> serverData.serverType() == serverType);
    }
}
