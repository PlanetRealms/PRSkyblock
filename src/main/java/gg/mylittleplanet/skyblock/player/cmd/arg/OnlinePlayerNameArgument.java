package gg.mylittleplanet.skyblock.player.cmd.arg;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(MLPMessages.PLAYER_OFFLINE.get()));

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
                            ErrorLog.unexpectedError(
                                    DebugSourceImpl.COMMAND_ARGUMENTS,
                                    "Failed to replace suggestions for a command",
                                    ex
                            );
                            return List.of();
                        })
        ));
    }
}
