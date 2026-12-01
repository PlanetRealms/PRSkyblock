package com.planetrealms.skyblock.player.deferred_messages;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Handles player login and logout events to manage player data.
 * This listener preloads player data on login and saves it on logout.
 */
@PRListener
public class PlayerDeferredMessagesListener implements Listener {
    private final PlayerDeferredMessagesManager deferredMessagesManager = INSTANCE.getPlayerDeferredMessagesManager();
    private final PRSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerLogin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final List<DeferredMessage> messageList = deferredMessagesManager.get(playerId, false);
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "Processing deferred messages for player " + playerId + ": " +
                            (messageList == null ? "no messages" : messageList.size() + " messages")
            );
            if (messageList == null || messageList.isEmpty())
                return; // no messages to process

            final PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
            final UUID currentPlanetId = prPlayer != null
                    ? prPlayer.getPlanetId()
                    : this.playerManager.getPlanetIdForPlayer(playerId);

            // Process all deferred messages for the player
            for (DeferredMessage message : messageList) {
                final Map<String, String> metadata = message.getMetadata();
                final String memberPlanetId = metadata.get(DeferredMessageMetadataKeys.MEMBER_PLANET_ID);
                if (memberPlanetId != null && !currentPlanetId.toString().equals(memberPlanetId)) {
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                            "Skipping stale planet deferred message for player " + playerId +
                                    " (current planet: " + currentPlanetId + ", message planet: " + memberPlanetId +
                                    ", type: " + message.getType() + ")"
                    );
                    continue;
                }

                if (!message.getMessage().isBlank())
                    player.sendMessage(ColorUtils.color(message.getMessage()));

                if (message.getSound() != null)
                    sounds.get(message.getSound()).play(player);

                if (message.getActions() != null && !message.getActions().isEmpty()) {
                    final PRPlayer actionPlayer = prPlayer != null ? prPlayer : this.playerManager.get(player);
                    this.actionManager.runActionAsync(
                                    new PlayerActionContext(actionPlayer),
                                    message.getActions(),
                                    new HashMap<>(),
                                    false
                            )
                            .join();
                }
            }

            deferredMessagesManager.remove(playerId);
            deferredMessagesManager.saveAction();
        }));
    }

}
