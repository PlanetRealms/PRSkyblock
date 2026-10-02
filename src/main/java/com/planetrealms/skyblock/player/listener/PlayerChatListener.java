package com.planetrealms.skyblock.player.listener;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.chat.transformations.ChatTransformationManager;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerChatListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        INSTANCE.getPlayerChatManager().sendMessage(event.getPlayer(), new HashSet<>(), event.signedMessage().message());
        event.viewers().clear();
    }

    @EventHandler
    public void onTabComplete(AsyncTabCompleteEvent event) {
        if (!event.isCommand() && event.getSender() instanceof Player player) {
            final String buffer = event.getBuffer();
            final int lastSpace = buffer.lastIndexOf(' ');
            final String lastToken = lastSpace == -1 ? buffer : buffer.substring(lastSpace + 1);

            List<String> completions = new ArrayList<>();

            // Emoji / Transformation tab completion
            if (Boolean.TRUE.equals(ChatConfig.TRANSFORMATIONS_ENABLED.get())) {
                for (ChatTransformationManager.TransformationGroup group : ChatTransformationManager.getGroups()) {
                    if (group.permission().isEmpty() || player.hasPermission(group.permission())) {
                        for (String shortcut : group.mappings().keySet()) {
                            if (shortcut.toLowerCase().startsWith(lastToken.toLowerCase())) {
                                completions.add(shortcut);
                            }
                        }
                    }
                }
            }

            // Mentions tab completion
            if (Boolean.TRUE.equals(ChatConfig.MENTIONS_ENABLED.get())) {
                String mentionPerm = ChatConfig.MENTIONS_PERMISSION.get();
                if (mentionPerm == null || mentionPerm.isEmpty() || player.hasPermission(mentionPerm)) {
                    if (lastToken.startsWith("@")) {
                        String namePrefix = lastToken.substring(1).toLowerCase();
                        for (String name : INSTANCE.getPlayerManager().getAllOnlinePlayerNames()) {
                            if (name.toLowerCase().startsWith(namePrefix)) {
                                completions.add("@" + name);
                            }
                        }
                    }
                }
            }

            if (!completions.isEmpty()) {
                completions.forEach(event::addCompletions);
            }
        }
    }
}
