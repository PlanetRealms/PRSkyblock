package com.planetrealms.skyblock.player.cmd.arg;

import com.google.common.collect.BiMap;
import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Custom argument containing all known player names.
 * Player name is known if it exists in the database.
 * If the player name is not known, an error is thrown
 * and a sound is played to the player.
 * The argument also provides suggestions for all known player names.
 */
public class KnownPlayerNameArgument extends CustomArgument<String, String> {

    public KnownPlayerNameArgument(@NotNull String nodeName, boolean suggestOnlyOnline) {
        super(new StringArgument(nodeName), info -> {
            final String playerName = info.input();

            final BiMap<UUID, String> allPlayers = INSTANCE.getPlayerManager().getAllDatabasePlayers();

            if (!allPlayers.containsValue(playerName)) {
                if (info.sender() instanceof Player player)
                    INSTANCE.getSounds().get("unknown-player").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.UNKNOWN_PLAYER.get(),
                        Placeholder.parsed("player", playerName)
                ));
            }

            return playerName;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info ->
                CompletableFuture.supplyAsync(() -> {
                            if (suggestOnlyOnline)
                                return INSTANCE.getPlayerManager().getOnlinePlayers(true).values().stream()
                                        .map(BiMap::values)
                                        .flatMap(Set::stream)
                                        .map(RemotePlayerData::getPlayerName)
                                        .toList();

                            return INSTANCE.getPlayerManager().getAllDatabasePlayers().values();
                        })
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
