package com.planetrealms.skyblock.player.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.chat.task.ChatCompletionTask;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.HashSet;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerChatListener implements Listener {

    public PlayerChatListener() {
        INSTANCE.getTaskScheduler().schedule(new ChatCompletionTask(INSTANCE));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        INSTANCE.getPlayerChatManager().sendMessage(event.getPlayer(), new HashSet<>(), event.signedMessage().message());
        event.viewers().clear();
    }
}
