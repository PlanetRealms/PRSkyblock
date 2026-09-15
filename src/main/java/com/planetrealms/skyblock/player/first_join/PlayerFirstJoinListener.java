package com.planetrealms.skyblock.player.first_join;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerFirstJoinListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerFirstJoin(PRPlayerJoinEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        if (!prPlayer.isFirstJoin()) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 40, ctx -> {
            final String playerName = prPlayer.getPlayerName();
            if (playerName == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_CONNECTION,
                        String.format("Player %s has null player name on first join", prPlayer.getPlayerId())
                );
                return;
            }
            PlayerFirstJoinConfig.CONSOLE_COMMANDS.get().forEach(cmd -> {
                final String finalCmd = cmd.replace("<player>", playerName);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
            });
        }));
    }
}
