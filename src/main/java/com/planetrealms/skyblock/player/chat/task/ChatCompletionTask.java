package com.planetrealms.skyblock.player.chat.task;

import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.chat.config.TransformationGroup;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Keeps custom chat completions synchronized with chat configuration, permissions,
 * and the players currently online across the network.
 */
public final class ChatCompletionTask extends AbstractTask {
    private final Map<UUID, Set<String>> sentCompletions = new HashMap<>();

    public ChatCompletionTask(@NotNull final JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(20L)
                .build();
    }

    @Override
    public void execute(@NotNull final TaskContext taskContext) {
        final Set<String> onlinePlayerNames = INSTANCE.getPlayerManager().getOnlinePlayers(true).values().stream()
                .map(Map::values)
                .flatMap(Collection::stream)
                .map(RemotePlayerData::getPlayerName)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
        final Set<UUID> onlinePlayerIds = new HashSet<>();

        for (final Player player : Bukkit.getOnlinePlayers()) {
            final UUID playerId = player.getUniqueId();
            onlinePlayerIds.add(playerId);

            final Set<String> current = this.createCompletions(player, onlinePlayerNames);
            final Set<String> previous = this.sentCompletions.getOrDefault(playerId, Set.of());

            final Set<String> removed = new HashSet<>(previous);
            removed.removeAll(current);
            if (!removed.isEmpty())
                player.removeCustomChatCompletions(removed);

            final Set<String> added = new HashSet<>(current);
            added.removeAll(previous);
            if (!added.isEmpty())
                player.addCustomChatCompletions(added);

            this.sentCompletions.put(playerId, Set.copyOf(current));
        }

        this.sentCompletions.keySet().removeIf(playerId -> !onlinePlayerIds.contains(playerId));
    }

    private @NotNull Set<String> createCompletions(
            @NotNull final Player player,
            @NotNull final Set<String> onlinePlayerNames
    ) {
        final Set<String> completions = new HashSet<>();

        for (final TransformationGroup group : ChatConfig.TRANSFORMATIONS_GROUPS.get()) {
            final String permission = group.permission();
            if (permission != null && !permission.isEmpty() && !player.hasPermission(permission))
                continue;

            completions.addAll(group.mappings().keySet());
        }

        if (ChatConfig.MENTIONS_ENABLED.get() && player.hasPermission("pr.chat.mentions")) {
            final String mentionCharacter = getConfiguredValue(ChatConfig.MENTIONS_CHARACTER.get(), "@");
            onlinePlayerNames.stream()
                    .map(playerName -> mentionCharacter + playerName)
                    .forEach(completions::add);
        }

        if (player.hasPermission("pr.chat.item")) {
            final String itemToken = getConfiguredValue(ChatConfig.ITEM_TOKEN.get(), "[item]");
            completions.add(itemToken);
        }

        return completions;
    }

    private static @NotNull String getConfiguredValue(
            final String configured,
            @NotNull final String fallback
    ) {
        return configured == null || configured.isEmpty() ? fallback : configured;
    }
}
