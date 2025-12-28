package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.proxy.backend_bound.ProxyBackendBoundEventSubscriber;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerNetworkQuitEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyPlayerNetworkQuitEvent.class)
public class ProxyPlayerNetworkQuitListener implements ProxyBackendBoundEventSubscriber<ProxyPlayerNetworkQuitEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull ProxyPlayerNetworkQuitEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
        if (mlpPlayer == null) {
            final RemotePlayerData remotePlayerData = this.playerManager.getRemotePlayerData(playerId);
            if (remotePlayerData == null) return;

            final UUID memberPlanet = remotePlayerData.getMemberPlanet();

            this.notifyPlanetMembers(playerId, playerName, memberPlanet);
            this.playerManager.removeFromNetwork(playerId);
            this.planetManager.shutdownPlanetsForPlayer(playerId);
            return;
        }

        this.playerManager.removeFromCache(playerId);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            new MLPPlayerQuitEvent(mlpPlayer, false).callEvent();

            final UUID memberPlanet = mlpPlayer.getMemberPlanet();
            this.notifyPlanetMembers(playerId, playerName, memberPlanet);

            this.planetManager.shutdownPlanetsForPlayer(playerId);
        }));

        // we need to save the player data again to update the last seen timestamp
        mlpPlayer.setLastSeenTimestamp(System.currentTimeMillis());
        this.playerManager.saveValue(mlpPlayer);
    }

    private void notifyPlanetMembers(@NotNull UUID playerId, @NotNull String playerName, @Nullable UUID memberPlanet) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final List<UUID> involvingPlanets = new ArrayList<>();
        involvingPlanets.add(playerId);
        if (memberPlanet != null)
            involvingPlanets.add(memberPlanet);

        Bukkit.getOnlinePlayers().stream()
                .filter(member -> !member.getUniqueId().equals(playerId))
                .filter(player -> involvingPlanets.contains(playerManager.getPlanetIdForPlayer(player.getUniqueId())))
                .forEach(memberPlayer -> {
                    memberPlayer.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_PLAYER_NETWORK_QUIT.get(),
                            Placeholder.parsed("player", playerName)
                    ));
                    sounds.get("planet-player-network-quit").play(memberPlayer);
                });
    }
}
