package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerDisconnectEvent;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerDisconnectHandledEvent;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerDisconnectEvent.class)
public class DownstreamPlayerDisconnectListener implements ProtocolEventSubscriber<DownstreamPlayerDisconnectEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerDisconnectEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
        if (mlpPlayer == null) {
            final RemotePlayerData remotePlayerData = this.playerManager.getRemotePlayerData(playerId);
            if (remotePlayerData == null) {
                System.out.println("Remote player data is null!");
                return;
            }

            final UUID memberPlanet = this.playerManager.getPlanetIdForPlayer(playerId);

            this.notifyPlanetMembers(playerId, playerName, memberPlanet);
            this.playerManager.removeFromNetwork(playerId);
            this.planetManager.shutdownInactivePlanetsForPlayer(playerId);
            return;
        }

        this.playerManager.removeFromCache(playerId);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            new MLPPlayerQuitEvent(mlpPlayer, false).callEvent();

            final UUID memberPlanet = this.playerManager.getPlanetIdForPlayer(playerId);
            this.notifyPlanetMembers(playerId, playerName, memberPlanet);

            this.planetManager.shutdownInactivePlanetsForPlayer(playerId);
        }));

        UUID lastPlanetId = null;
        if (INSTANCE.getServerType() == ProtocolServerType.PLANETS) {
            final LocationData locationData = mlpPlayer.getLastSeenLocations().get(ProtocolServerType.PLANETS);

            if (locationData != null) {
                final String worldName = locationData.worldName();
                final UUID planet = this.planetWorldManager.getPlanetOwnerId(worldName);
                if (planet != null)
                    lastPlanetId = planet;
            }
        }

        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlayerDisconnectHandledEvent(playerId, lastPlanetId));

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
