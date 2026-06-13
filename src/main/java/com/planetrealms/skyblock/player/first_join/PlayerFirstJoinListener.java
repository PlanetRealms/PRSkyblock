package com.planetrealms.skyblock.player.first_join;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerFirstJoinListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerFirstJoin(PRPlayerJoinEvent event) {
        final PRPlayer PRPlayer = event.getPlayer();
        if (!PRPlayer.isFirstJoin()) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 40, ctx ->
                PlayerFirstJoinConfig.CONSOLE_COMMANDS.get().forEach(cmd -> {
                    final String finalCmd = cmd.replace("<player>", PRPlayer.getPlayerName());
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
                })
        ));
    }
}
