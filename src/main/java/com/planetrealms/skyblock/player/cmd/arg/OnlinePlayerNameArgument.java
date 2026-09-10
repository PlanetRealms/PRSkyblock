package com.planetrealms.skyblock.player.cmd.arg;

import com.google.common.collect.BiMap;
import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Custom argument similar to {@link KnownPlayerNameArgument} but it only allows online players
 */
public class OnlinePlayerNameArgument extends CustomArgument<String, String> {

    public OnlinePlayerNameArgument(@NotNull String nodeName, boolean includeLocal) {
        super(new StringArgument(nodeName), info -> {
            final String playerName = info.input();

            final List<String> allPlayers = INSTANCE.getPlayerManager().getOnlinePlayers(includeLocal).values().stream()
                    .map(Map::values)
                    .flatMap(Collection::stream)
                    .map(RemotePlayerData::getPlayerName)
                    .toList();

            if (!allPlayers.contains(playerName))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(PRMessages.PLAYER_OFFLINE.get()));

            return playerName;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info ->
                CompletableFuture.<Collection<String>>supplyAsync(() ->
                                INSTANCE.getPlayerManager().getOnlinePlayers(includeLocal).values().stream()
                                        .map(BiMap::values)
                                        .flatMap(Set::stream)
                                        .map(RemotePlayerData::getPlayerName)
                                        .toList()
                        )
                        .exceptionally(ex -> {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.COMMAND_ARGUMENTS,
                                    "Failed to replace suggestions for a command",
                                    ex
                            );
                            return List.of();
                        })
        ));
    }
}
