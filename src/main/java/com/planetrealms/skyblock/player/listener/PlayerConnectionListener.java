package com.planetrealms.skyblock.player.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.config.PlayerConfig;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerJoinEvent;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import me.clip.placeholderapi.PlaceholderAPI;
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
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRListener
public class PlayerConnectionListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final ProtocolServerType serverType = INSTANCE.getServerType();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerJoin(PlayerJoinEvent event) {
        event.joinMessage(null);

        final Player player = event.getPlayer();

        final UUID playerId = player.getUniqueId();
        final PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    "PRPlayer not found in cache for player " + playerId + " on join event. "
                            + "This should not happen, as the player should have been loaded by proxy request event before joining the server."
            );
            return;
        }
        final String playerName = player.getName();
        final String oldPlayerName = prPlayer.getPlayerName();

        this.playerManager.setPlayerName(prPlayer, playerName);
        prPlayer.getMomentumData().getMomentumBossBar().addPlayer(player);
        prPlayer.setLastServerType(this.serverType);

        new PRPlayerJoinEvent(prPlayer).callEvent();

        this.teleportManager.handleJoinLocation(prPlayer);

        final boolean initialJoin = prPlayer.isInitialJoin();
        INSTANCE.getRemoteEventBus().post(new RemotePlayerJoinEvent(RemotePlayerData.of(prPlayer), oldPlayerName, initialJoin));

        if (initialJoin) {
            PlayerConfig.getConnectionConfigData(player)
                    .ifPresent(data -> {
                        final String message = data.joinMessage();
                        this.playerManager.broadcastProxyMessage(
                                ColorUtils.color(
                                        PlaceholderAPI.setPlaceholders(player, message),
                                        Placeholder.parsed("player", playerName)
                                )
                        );
                    });
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPRQuit(PRPlayerQuitEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final var leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(LeaderboardType.PLAYER_PLAYTIME.name());
        if (leaderboard != null)
            leaderboard.modifyEntry(LeaderboardEntry.forPlayerPlaytime(prPlayer), prPlayer.getTotalPlayTimeMillis());

        INSTANCE.getRemoteEventBus().post(new RemotePlayerDataModifyEvent(RemotePlayerData.of(prPlayer), true));

        if (event.isSwitchingServers()) return;

        final Player player = prPlayer.getOnlinePlayer();
        if (player == null) return;

        PlayerConfig.getConnectionConfigData(player)
                .ifPresent(data ->
                        this.playerManager.broadcastProxyMessage(
                                ColorUtils.color(
                                        PlaceholderAPI.setPlaceholders(player, data.quitMessage()),
                                        Placeholder.parsed("player", player.getName())
                                )
                        ));
    }


    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        event.quitMessage(null);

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
