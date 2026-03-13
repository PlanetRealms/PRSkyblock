package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.HashSet;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerChatListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        INSTANCE.getPlayerChatManager().sendMessage(event.getPlayer(), new HashSet<>(), event.signedMessage().message());
        event.viewers().clear();
    }
}
