package gg.mylittleplanet.skyblock.message_queue;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.event.registry.EventRegistry;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;

public class TestListener implements Listener, EventSubscriber<TestEvent> {

    public TestListener(EventRegistry<RabbitEvent> registry) {
        Bukkit.getPluginManager().registerEvents(this, MLPSkyblock.INSTANCE);
        registry.subscribe(TestEvent.class, this);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        System.out.println("PLAYER JOINED: " + event.getPlayer().getName());

        MLPSkyblock.INSTANCE.getRabbitEventBus().post(new TestEvent("Player " + event.getPlayer().getName() + " joined the server!"));
        System.out.println("MESSAGE SENT TO RABBITMQ: Player " + event.getPlayer().getName() + " joined the server!");
    }
    
    @EventHandler
    private void onPlayerJump(PlayerJumpEvent event) {
        System.out.println("PLAYER JUMPED: " + event.getPlayer().getName());

        MLPSkyblock.INSTANCE.getRabbitEventBus().post(new TestEventExtend(
                "Player " + event.getPlayer().getName() + " jumped!", System.currentTimeMillis()
        ));

        MLPSkyblock.INSTANCE.getRabbitEventBus().post(new OtherEvent(
                "Player " + event.getPlayer().getName() + " jumped 222!"
        ));
        System.out.println("MESSAGE SENT TO RABBITMQ: Player " + event.getPlayer().getName() + " jumped!");
    }

    @Override
    public void on(@NotNull TestEvent testEvent) throws Throwable {
        System.out.println("MESSSAAAAAAAAAAAAAAAAAGE: " + testEvent);
    }
}
