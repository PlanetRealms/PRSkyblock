package gg.mylittleplanet.skyblock.message_queue;

import com.google.common.eventbus.AllowConcurrentEvents;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

@MLPListener
public class TestListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        System.out.println("PLAYER JOINED: " + event.getPlayer().getName());

        MLPSkyblock.INSTANCE.getRabbitEventBus().post(new TestEvent("Player " + event.getPlayer().getName() + " joined the server!"));
        System.out.println("MESSAGE SENT TO RABBITMQ: Player " + event.getPlayer().getName() + " joined the server!");
    }
}
