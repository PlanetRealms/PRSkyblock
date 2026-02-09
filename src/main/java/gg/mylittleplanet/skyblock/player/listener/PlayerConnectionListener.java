package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.event.player.UpstreamPlayerBroadcastEvent;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.net.URL;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

@MLPListener
public class PlayerConnectionListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final ProtocolServerType serverType = INSTANCE.getServerType();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler
    public void onAsyncLogin(AsyncPlayerPreLoginEvent event) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(event.getUniqueId());
        if (mlpPlayer == null) {
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    ColorUtils.color(
                            MLPMessages.UNEXPECTED_ERROR.get()
                    )
            );
            // If we're here, something went drastically wrong.
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onPlayerJoin(PlayerJoinEvent event) {
        event.joinMessage(null);

        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
        final String playerName = player.getName();
        final String oldPlayerName = mlpPlayer.getPlayerName();

        this.playerManager.setPlayerName(mlpPlayer, playerName);
        final URL skinUrl = player.getPlayerProfile().getTextures().getSkin();
        this.playerManager.setPlayerTexture(mlpPlayer, skinUrl);
        mlpPlayer.getMomentumData().getMomentumBossBar().addPlayer(player);
        mlpPlayer.setLastServerType(this.serverType);

        new MLPPlayerJoinEvent(mlpPlayer).callEvent();

        this.teleportManager.handleJoinLocation(mlpPlayer);

        final boolean initialJoin = mlpPlayer.isInitialJoin();
        INSTANCE.getRemoteEventBus().post(new RemotePlayerJoinEvent(RemotePlayerData.of(mlpPlayer), playerName, skinUrl, oldPlayerName, initialJoin));

        if (initialJoin)
            PlayerConfig.getConnectionConfigData(player)
                    .ifPresent(data -> {
                        final String message = data.joinMessage();
                        this.broadcastConnectionMessage(player, message);
                    });
    }


    // TODO decide whether this belongs on proxy or skyblock
    private void broadcastConnectionMessage(@NotNull Player player, @NotNull String message) {
        if (message.isEmpty()) return;

        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlayerBroadcastEvent(
                message.replace(
                        "<player>", player.getName()
                )
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        event.quitMessage(null);

        final UUID playerId = player.getUniqueId();
        // the first world is always the main world where player data is stored
        final World dataWorld = Bukkit.getWorlds().getFirst();
        final File playerDataFile = new File(dataWorld.getWorldFolder(), "playerdata/" + playerId + ".dat");
        final File playerDataFileOld = new File(dataWorld.getWorldFolder(), "playerdata/" + playerId + ".dat_old");
        taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 20L, ctx -> {
                    try {
                        if (playerDataFile.exists())
                            playerDataFile.delete();
                        if (playerDataFileOld.exists())
                            playerDataFileOld.delete();
                    } catch (Exception e) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                "Failed to delete player data files for player " + playerId,
                                e
                        );
                    }
                }
        ));
    }
}
