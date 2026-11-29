package com.planetrealms.skyblock.player.first_join;

import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class PlayerFirstJoinConfig extends ConfigPropertyClass {

    public PlayerFirstJoinConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "player/chat/player_first_join.yml")));
    }

    public record ServerFirstJoinSettings(
            int delayTicks,
            List<String> consoleCommands,
            List<String> playerCommands
    ) {}

    public static Map<ProtocolServerType, ServerFirstJoinSettings> parseServerSettings(org.bukkit.configuration.file.YamlConfiguration config) {
        final Map<ProtocolServerType, ServerFirstJoinSettings> map = new EnumMap<>(ProtocolServerType.class);

        for (ProtocolServerType type : ProtocolServerType.values()) {
            final String typeName = type.name();
            // Check uppercase (primary) and lowercase (fallback) section names
            String basePath = null;
            if (config.isConfigurationSection(typeName)) {
                basePath = typeName;
            } else if (config.isConfigurationSection(typeName.toLowerCase())) {
                basePath = typeName.toLowerCase();
            }

            if (basePath != null) {
                final int delay = config.getInt(basePath + ".delay-ticks", 40);
                final List<String> consoleCmds = config.getStringList(basePath + ".console-commands");
                final List<String> playerCmds = config.getStringList(basePath + ".player-commands");
                map.put(type, new ServerFirstJoinSettings(delay, consoleCmds, playerCmds));
            }
        }

        // Backwards compatibility with top-level console-commands for LOBBY
        if (!map.containsKey(ProtocolServerType.LOBBY) && config.contains("console-commands")) {
            final List<String> legacyConsoleCmds = config.getStringList("console-commands");
            map.put(ProtocolServerType.LOBBY, new ServerFirstJoinSettings(40, legacyConsoleCmds, Collections.emptyList()));
        }

        return Collections.unmodifiableMap(map);
    }

    public static final ConfigProperty<Map<ProtocolServerType, ServerFirstJoinSettings>> SERVER_SETTINGS = new ConfigProperty<>(
            "server-settings",
            PlayerFirstJoinConfig::parseServerSettings
    );

    @Deprecated
    public static final ConfigProperty<List<String>> CONSOLE_COMMANDS = new ConfigProperty<>(
            "console-commands",
            config -> {
                final ServerFirstJoinSettings lobbySettings = SERVER_SETTINGS.get().get(ProtocolServerType.LOBBY);
                if (lobbySettings != null && !lobbySettings.consoleCommands().isEmpty()) {
                    return lobbySettings.consoleCommands();
                }
                return config.getStringList("console-commands");
            }
    );

    public static @Nullable ServerFirstJoinSettings getSettings(@NotNull ProtocolServerType serverType) {
        return SERVER_SETTINGS.get().get(serverType);
    }

    public static void executeCommands(@NotNull Player player, @Nullable List<String> consoleCommands, @Nullable List<String> playerCommands) {
        final String playerName = player.getName();
        if (consoleCommands != null) {
            for (String cmd : consoleCommands) {
                final String finalCmd = cmd.replace("<player>", playerName);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd.startsWith("/") ? finalCmd.substring(1) : finalCmd);
            }
        }
        if (playerCommands != null) {
            for (String cmd : playerCommands) {
                final String finalCmd = cmd.replace("<player>", playerName);
                player.performCommand(finalCmd.startsWith("/") ? finalCmd.substring(1) : finalCmd);
            }
        }
    }
}
