package com.planetrealms.skyblock.config;

import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.Set;
import java.util.stream.Collectors;

public class PRConfig extends ConfigPropertyClass {

    public PRConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "config.yml")));
    }

    public static class MongoDB {
        public static final ConfigProperty<String> HOST = new ConfigProperty<>("mongodb.host");
        public static final ConfigProperty<Integer> PORT = new ConfigProperty<>("mongodb.port");
        public static final ConfigProperty<String> AUTH = new ConfigProperty<>("mongodb.auth");
        public static final ConfigProperty<String> USERNAME = new ConfigProperty<>("mongodb.username");
        public static final ConfigProperty<String> PASSWORD = new ConfigProperty<>("mongodb.password");
        public static final ConfigProperty<String> DATABASE = new ConfigProperty<>("mongodb.database");
        public static final ConfigProperty<String> URI = new ConfigProperty<>("mongodb.uri");
    }

    public static class RabbitMQ {
        public static final ConfigProperty<String> HOST = new ConfigProperty<>("rabbitmq.host");
        public static final ConfigProperty<Integer> PORT = new ConfigProperty<>("rabbitmq.port");
        public static final ConfigProperty<String> USERNAME = new ConfigProperty<>("rabbitmq.username");
        public static final ConfigProperty<String> PASSWORD = new ConfigProperty<>("rabbitmq.password");
        public static final ConfigProperty<String> EVENTS_EXCHANGE = new ConfigProperty<>("rabbitmq.events-exchange");
        public static final ConfigProperty<String> PROXY_EVENTS_EXCHANGE = new ConfigProperty<>("rabbitmq.proxy-events-exchange");
    }

    /**
     * Optional restrictions for player teleport commands.
     * Empty permission or server-types means no restriction.
     * The planet-go rule also applies to /planet home (the same command).
     */
    public static class TeleportCommands {
        public static final ConfigProperty<String> SPAWN_PERMISSION = new ConfigProperty<>(
                "teleport-commands.spawn.permission", config -> config.getString("teleport-commands.spawn.permission", "")
        );
        public static final ConfigProperty<Set<ProtocolServerType>> SPAWN_SERVER_TYPES = serverTypes("teleport-commands.spawn.server-types");

        public static final ConfigProperty<String> NETHER_PERMISSION = new ConfigProperty<>(
                "teleport-commands.nether.permission", config -> config.getString("teleport-commands.nether.permission", "")
        );
        public static final ConfigProperty<Set<ProtocolServerType>> NETHER_SERVER_TYPES = serverTypes("teleport-commands.nether.server-types");

        public static final ConfigProperty<String> PLANET_GO_PERMISSION = new ConfigProperty<>(
                "teleport-commands.planet-go.permission", config -> config.getString("teleport-commands.planet-go.permission", "")
        );
        public static final ConfigProperty<Set<ProtocolServerType>> PLANET_GO_SERVER_TYPES = serverTypes("teleport-commands.planet-go.server-types");

        private static ConfigProperty<Set<ProtocolServerType>> serverTypes(String path) {
            return new ConfigProperty<>(path, config -> config.getStringList(path)
                    .stream()
                    .map(ProtocolServerType::valueOf)
                    .collect(Collectors.toUnmodifiableSet())
            );
        }
    }
}
