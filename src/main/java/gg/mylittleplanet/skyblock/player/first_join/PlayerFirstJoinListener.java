package gg.mylittleplanet.skyblock.player.first_join;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerFirstJoinListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerFirstJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        if (!mlpPlayer.isFirstJoin()) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 40, ctx ->
                PlayerFirstJoinConfig.CONSOLE_COMMANDS.get().forEach(cmd -> {
                    final String finalCmd = cmd.replace("<player>", mlpPlayer.getPlayerName());
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
                })
        ));
    }
}
