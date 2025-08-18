package gg.mylittleplanet.skyblock.chat.listeners;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

@MLPListener
public class ChatQuitListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // remove stored players on quit
        MLPSkyblock.INSTANCE.getChatManager().remove(event.getPlayer().getUniqueId());
    }
}
