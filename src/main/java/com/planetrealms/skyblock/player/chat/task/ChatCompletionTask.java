package com.planetrealms.skyblock.player.chat.task;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.chat.config.TransformationGroup;
import com.planetrealms.skyblock.player.chat.processor.ChatProcessor;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Keeps custom chat completions synchronized with chat configuration, permissions,
 * and the players currently online across the network.
 */
public final class ChatCompletionTask extends AbstractTask {
    private final Cache<Player, Set<String>> sentCompletions = CacheBuilder.newBuilder()
            .weakKeys()
            .expireAfterAccess(Duration.ofSeconds(10))
            .build();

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
        final Collection<? extends Player> online = Bukkit.getOnlinePlayers();
        if (online.isEmpty()) return;

        final Set<String> onlinePlayerNames = INSTANCE.getPlayerManager().getOnlinePlayers(true).values().stream()
                .map(Map::values)
                .flatMap(Collection::stream)
                .map(RemotePlayerData::getPlayerName)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());

        for (final Player player : online) {
            final Set<String> current = this.createCompletions(player, onlinePlayerNames);
            final Set<String> previous = this.sentCompletions.getIfPresent(player);

            if (previous != null && previous.equals(current)) continue;

            final Set<String> previousCompletions = previous == null ? Set.of() : previous;

            final Set<String> removed = new HashSet<>(previousCompletions);
            removed.removeAll(current);
            if (!removed.isEmpty())
                player.removeCustomChatCompletions(removed);

            final Set<String> added = new HashSet<>(current);
            added.removeAll(previousCompletions);
            if (!added.isEmpty())
                player.addCustomChatCompletions(added);

            this.sentCompletions.put(player, Set.copyOf(current));
        }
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
            final String mentionChar = ChatProcessor.getMentionCharacter();
            for (final String playerName : onlinePlayerNames)
                completions.add(mentionChar + playerName);
        }

        if (player.hasPermission("pr.chat.item"))
            completions.add(ChatProcessor.getItemToken());

        return completions;
    }
}
