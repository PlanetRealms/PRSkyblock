package com.planetrealms.skyblock.cmd.config;

import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.util.Set;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Optional permissions and server-type restrictions for player navigation commands.
 * The /planet go rule also applies to its /planet home alias.
 */
@NotNullByDefault
public class NavigationCommandConfig extends ConfigPropertyClass {

    public NavigationCommandConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "cmd/navigation_commands.yml")));
    }

    public static final ConfigProperty<String> SPAWN_PERMISSION = new ConfigProperty<>("spawn.permission");
    public static final ConfigProperty<Set<ProtocolServerType>> SPAWN_SERVER_TYPES = serverTypes("spawn.server-types");

    public static final ConfigProperty<String> NETHER_PERMISSION = new ConfigProperty<>("nether.permission");
    public static final ConfigProperty<Set<ProtocolServerType>> NETHER_SERVER_TYPES = serverTypes("nether.server-types");
    public static final ConfigProperty<String> PLANET_GO_PERMISSION = new ConfigProperty<>("planet-go.permission");
    public static final ConfigProperty<Set<ProtocolServerType>> PLANET_GO_SERVER_TYPES = serverTypes("planet-go.server-types");

    private static ConfigProperty<Set<ProtocolServerType>> serverTypes(String path) {
        return new ConfigProperty<>(path, config -> config.getStringList(path)
                .stream()
                .map(ProtocolServerType::valueOf)
                .collect(Collectors.toUnmodifiableSet())
        );
    }
}
