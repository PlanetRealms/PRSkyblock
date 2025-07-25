package gg.mylittleplanet.skyblock.player.deferred_messages;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Handles player login and logout events to manage player data.
 * This listener preloads player data on login and saves it on logout.
 */
@MLPListener
@MLPRemoteListener(eventType = RemotePlayerJoinEvent.class)
public class PlayerDeferredMessagesListener implements Listener {
    private final PlayerDeferredMessagesManager deferredMessagesManager = INSTANCE.getPlayerDeferredMessagesManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerLogin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final List<DeferredMessage> messageList = deferredMessagesManager.get(playerId);
            if (messageList == null || messageList.isEmpty())
                return; // no messages to process

            // Process all deferred messages for the player
            for (DeferredMessage message : messageList) {
                if (message.getExpiration() != -1 && message.getExpiration() <= System.currentTimeMillis())
                    // Message has expired, skip it
                    continue;

                player.sendMessage(ColorUtils.color(message.getMessage()));
                if (message.getSound() != null)
                    sounds.get(message.getSound()).play(player);
            }

            deferredMessagesManager.remove(playerId);
            deferredMessagesManager.saveAction();
        }));
    }

}
