package com.planetrealms.skyblock.player.first_join;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerFirstJoinListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onLobbyFirstJoin(PRPlayerJoinEvent event) {
        if (INSTANCE.getServerType() != ProtocolServerType.LOBBY) return;

        final PRPlayer prPlayer = event.getPlayer();
        if (!prPlayer.isFirstJoin()) return;

        final ServerFirstJoinSettings settings = PlayerFirstJoinConfig.getSettings(ProtocolServerType.LOBBY);
        if (settings == null) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, settings.delayTicks(), ctx -> {
            final Player player = prPlayer.getOnlinePlayer();
            if (player == null || !player.isOnline()) {
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_CONNECTION,
                        String.format("Player %s is no longer online when running lobby first join commands", prPlayer.getPlayerId())
                );
                return;
            }

            PlayerFirstJoinConfig.executeCommands(
                    player,
                    settings.consoleCommands(),
                    settings.playerCommands()
            );
        }));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlanetEnter(PlayerPlanetEnterEvent event) {
        if (INSTANCE.getServerType() != ProtocolServerType.PLANETS) return;

        final PlanetData planetData = event.getPlanetInstance().getPlanetData();
        final PRPlayer prPlayer = event.getPlayer();

        if (!prPlayer.getPlayerId().equals(planetData.getPlanetId())) return;
        if (!planetData.isFirstJoin()) return;

        planetData.setFirstJoin(false);

        final ServerFirstJoinSettings settings = PlayerFirstJoinConfig.getSettings(ProtocolServerType.PLANETS);
        if (settings == null) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, settings.delayTicks(), ctx -> {
            final Player player = prPlayer.getOnlinePlayer();
            if (player == null || !player.isOnline()) {
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_CONNECTION,
                        String.format("Player %s is no longer online when running planet first join commands", prPlayer.getPlayerId())
                );
                return;
            }

            PlayerFirstJoinConfig.executeCommands(
                    player,
                    settings.consoleCommands(),
                    settings.playerCommands()
            );
        }));
    }
}
