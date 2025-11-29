package gg.mylittleplanet.skyblock.message_queue;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEventBus;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

/**
 * A specialized event bus for handling remote events in a distributed system using RabbitMQ.
 * This class extends the RabbitEventBus to provide functionality specific to remote events.
 */
public class RemoteEventBus extends RabbitEventBus<RemoteEvent> {
    private final @NotNull MLPSkyblock plugin;
    private final @NotNull TaskScheduler taskScheduler;

    public RemoteEventBus(@NotNull MLPSkyblock plugin,
                          @NotNull String exchangeName,
                          @NotNull Gson gson,
                          @NotNull Channel channel,
                          @NotNull String instanceId) {
        super(exchangeName, gson, channel, instanceId, RemoteEvent.class);
        this.plugin = plugin;
        this.taskScheduler = plugin.getTaskScheduler();
    }

    @Override
    public void postToServer(@NotNull RemoteEvent event, @NotNull String targetInstance) {
        if (Bukkit.isStopping()) {
            super.postToServer(event, targetInstance);
            return;
        }

        if (Bukkit.isPrimaryThread())
            taskScheduler.schedule(Tasks.async(plugin, ctx -> super.postToServer(event, targetInstance)));
        else
            super.postToServer(event, targetInstance);
    }

    @Override
    public void post(@NotNull RemoteEvent event) {
        if (Bukkit.isStopping()) {
            super.post(event);
            return;
        }

        if (Bukkit.isPrimaryThread())
            taskScheduler.schedule(Tasks.async(plugin, ctx -> super.post(event)));
        else
            super.post(event);
    }
}
