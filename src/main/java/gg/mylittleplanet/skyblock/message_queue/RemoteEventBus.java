package gg.mylittleplanet.skyblock.message_queue;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEventBus;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;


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
        final String className = event.getClass().getSimpleName();
        if (Bukkit.isStopping()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.REMOTE_EVENT_BUS,
                    "Posting event to server while Bukkit is stopping: %s -> %s".formatted(className, targetInstance)
            );
            super.postToServer(event, targetInstance);
            return;
        }

        if (Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.REMOTE_EVENT_BUS,
                    "Scheduling async postToServer: %s -> %s".formatted(className, targetInstance)
            );
            this.handlePlanetEventDebug(event, "Scheduling async postToServer of planet event: %s -> %s".formatted(className, targetInstance));
            taskScheduler.schedule(Tasks.async(plugin, ctx -> super.postToServer(event, targetInstance)));
        } else {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.REMOTE_EVENT_BUS,
                    "Posting event to server: %s -> %s".formatted(className, targetInstance)
            );
            this.handlePlanetEventDebug(event, "Posting of planet event to server: %s -> %s".formatted(className, targetInstance));
            super.postToServer(event, targetInstance);
        }
    }

    @Override
    public void post(@NotNull RemoteEvent event) {
        final String className = event.getClass().getSimpleName();
        if (Bukkit.isStopping()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.REMOTE_EVENT_BUS,
                    "Posting event while Bukkit is stopping: %s".formatted(className)
            );
            this.handlePlanetEventDebug(event, "Posting of planet event while stopping: %s".formatted(className));
            super.post(event);
            return;
        }

        if (Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.REMOTE_EVENT_BUS,
                    "Scheduling async post: %s".formatted(className)
            );
            this.handlePlanetEventDebug(event, "Scheduling async post of planet event: %s".formatted(className));
            taskScheduler.schedule(Tasks.async(plugin, ctx -> super.post(event)));
        } else {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.REMOTE_EVENT_BUS,
                    "Posting event: %s".formatted(className)
            );
            this.handlePlanetEventDebug(event, "Posting of planet event: %s".formatted(className));
            super.post(event);
        }
    }

    private void handlePlanetEventDebug(@NotNull RemoteEvent event, @NotNull String msg) {
        if (event.getClass().getSimpleName().toLowerCase().contains("planet"))
            DEBUG_LOGGER.debug(DebugSourceImpl.PLANET_EVENTS, msg);
    }
}
