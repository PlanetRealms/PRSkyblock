package com.planetrealms.skyblock.player.first_join;

import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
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

    public static Map<ProtocolServerType, ServerFirstJoinSettings> parseServerSettings(YamlConfiguration config) {
        final Map<ProtocolServerType, ServerFirstJoinSettings> map = new EnumMap<>(ProtocolServerType.class);

        for (ProtocolServerType type : ProtocolServerType.values()) {
            final String typeName = type.name();
            if (config.isConfigurationSection(typeName)) {
                final int delay = config.getInt(typeName + ".delay-ticks", 40);
                final List<String> consoleCmds = config.getStringList(typeName + ".console-commands");
                final List<String> playerCmds = config.getStringList(typeName + ".player-commands");
                map.put(type, new ServerFirstJoinSettings(delay, consoleCmds, playerCmds));
            }
        }

        return Collections.unmodifiableMap(map);
    }

    public static final ConfigProperty<Map<ProtocolServerType, ServerFirstJoinSettings>> SERVER_SETTINGS = new ConfigProperty<>(
            "server-settings",
            PlayerFirstJoinConfig::parseServerSettings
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
