package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.collision.PlayerCollisionManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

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
    private final PlayerCollisionManager collisionManager = INSTANCE.getPlayerCollisionManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerJoin(PlayerJoinEvent event) {
        event.joinMessage(null);

        final Player player = event.getPlayer();
        this.collisionManager.setCollisionRules(player);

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

        if (initialJoin) {
            PlayerConfig.getConnectionConfigData(player)
                    .ifPresent(data -> {
                        final String message = data.joinMessage();
                        this.playerManager.broadcastProxyMessage(
                                ColorUtils.color(
                                        message,
                                        Placeholder.parsed("player", playerName)
                                )
                        );
                    });
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMlpQuit(MLPPlayerQuitEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        if (event.isSwitchingServers()) return;
        
        PlayerConfig.getConnectionConfigData(player)
                .ifPresent(data ->
                        this.playerManager.broadcastProxyMessage(
                                ColorUtils.color(
                                        data.quitMessage(),
                                        Placeholder.parsed("player", player.getName())
                                )
                        ));
    }



    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        event.quitMessage(null);
        this.collisionManager.removePlayer(player);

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
