package com.planetrealms.skyblock.player.config;

import com.google.common.collect.Maps;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigItemBuilderConfigProperty;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class PlayerConfig extends ConfigPropertyClass {

    public PlayerConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "player/player_global_config.yml")));
    }

    public static final ConfigProperty<Integer> AFK_TIME_MILLIS = new ConfigProperty<>("afk-time-millis");
    public static final ConfigProperty<Integer> NO_MOMENTUM_TIMEOUT_MILLIS = new ConfigProperty<>("no-momentum-timeout-millis");
    public static final ConfigProperty<Integer> TP_REQUEST_EXPIRY_MILLIS = new ConfigProperty<>("tp-request-expiry-millis");
    public static final ConfigProperty<Integer> BACK_CMD_EXPIRY_MILLIS = new ConfigProperty<>("back-cmd-expiry-millis");
    public static final ConfigProperty<Integer> LOST_ITEM_EXPIRY_MILLIS = new ConfigProperty<>("lost-item-expiry-millis");
    public static final ConfigItemBuilderConfigProperty XP_BOTTLE_ITEM = new ConfigItemBuilderConfigProperty("xp-bottle-item");
    public static final ConfigProperty<SortedMap<Integer, PlayerConnectionConfigData>> CONNECTION_MESSAGES = new ConfigProperty<>("connection-messages", config -> {
        final ConfigurationSection section = config.getConfigurationSection("connection-messages");
        if (section == null)
            throw new IllegalStateException("No connection message section!");

        return section.getKeys(false)
                .stream()
                .map(str -> {
                    final ConfigurationSection connectionSection = section.getConfigurationSection(str);
                    final int priority = connectionSection.getInt("priority");
                    final String joinMessage = connectionSection.getString("join");
                    final String quitMessage = connectionSection.getString("quit");
                    final String permission = connectionSection.getString("permission");

                    return Maps.immutableEntry(priority, new PlayerConnectionConfigData(
                            joinMessage,
                            quitMessage,
                            permission
                    ));
                })
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue,
                        TreeMap::new
                ));
    });

    public static @NotNull Optional<@NotNull PlayerConnectionConfigData> getConnectionConfigData(@NotNull Player player) {
        return CONNECTION_MESSAGES.get()
                .values()
                .stream()
                .filter(data -> player.hasPermission(data.permission()))
                .findFirst();
    }
}
