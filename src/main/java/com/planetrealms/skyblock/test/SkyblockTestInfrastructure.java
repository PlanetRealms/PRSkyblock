package com.planetrealms.skyblock.test;

import com.planetrealms.event.EventSubscription;
import com.planetrealms.event.bus.EventBus;
import com.planetrealms.event.bus.SimpleEventBus;
import com.planetrealms.event.impl.rabbitmq.RabbitEvent;
import com.planetrealms.event.impl.rabbitmq.RabbitEventBus;
import com.planetrealms.event.registry.EventRegistry;
import com.planetrealms.event.registry.SimpleEventRegistry;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRConfig;
import com.planetrealms.skyblock.test.listeners.GetPlayerSnapshotTestListener;
import com.planetrealms.skyblock.test.listeners.SetPlayerTestStateListener;
import com.planetrealms.testevents.backend.impl.GetPlayerSnapshotEvent;
import com.planetrealms.testevents.backend.impl.SetPlayerTestStateEvent;
import org.jetbrains.annotations.NotNull;

public final class SkyblockTestInfrastructure {
    private final PRSkyblock plugin;
    private RabbitEventBus<RabbitEvent> eventBus;

    public SkyblockTestInfrastructure(PRSkyblock plugin) {
        this.plugin = plugin;
    }

    public void initialize() throws Exception {
        final EventRegistry<RabbitEvent> registry = new SimpleEventRegistry<>(RabbitEvent.class);
        final EventBus<RabbitEvent> localBus = new SimpleEventBus<>(registry, new EventBus.EventExceptionHandler() {
            @Override
            public <E> void eventExceptionCaught(@NotNull EventBus<? super E> bus,
                    @NotNull EventSubscription<? super E, ?> subscription, @NotNull E event,
                    @NotNull Throwable throwable) {
                PRSkyblock.DEBUG_LOGGER.error(DebugSourceImpl.TEST,
                        "Failed to dispatch test event " + event.getClass().getName(), throwable);
            }
        });

        registry.subscribe(GetPlayerSnapshotEvent.class, new GetPlayerSnapshotTestListener());
        registry.subscribe(SetPlayerTestStateEvent.class, new SetPlayerTestStateListener());

        final String exchange = PRConfig.Test.EXCHANGE.get();
        final String queueName = plugin.getServerId() + ".test.skyblock.events";
        eventBus = new RabbitEventBus<>(exchange, plugin.getGson(),
                plugin.getRabbitManager().createChannel(), plugin.getServerId(), localBus, registry);
        plugin.getRabbitManager().declareAndBindEphemeralQueue(queueName, exchange, 10000L,
                RabbitEventBus.BROADCAST_KEY, plugin.getServerId(), "skyblock");
        eventBus.startListening(queueName);
    }
}
