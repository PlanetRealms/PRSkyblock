package gg.mylittleplanet.skyblock.player.first_join;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

@MLPListener
public class PlayerFirstJoinListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerFirstJoin(MLPPlayerJoinEvent event) {
        System.out.println("FIRST JOIN = " + event.isFirstJoin());
        if (!event.isFirstJoin()) return;
        final MLPPlayer mlpPlayer = event.getPlayer();

        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                PlayerFirstJoinConfig.CONSOLE_COMMANDS.get().forEach(cmd -> {
                    final String finalCmd = cmd.replace("<player>", mlpPlayer.getPlayerName());
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
                })
        ));
    }
}
