package com.planetrealms.skyblock.player.chat.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Custom argument containing all blocked player names from a player.
 * Player name is known if it exists in the database.
 */
public class BlockedPlayerNameArgument extends CustomArgument<String, String> {

    public BlockedPlayerNameArgument(@NotNull String nodeName) {
        super(new StringArgument(nodeName), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
            final PRPlayer player = playerManager.getFromCache(bukkitPlayer.getUniqueId());

            final String targetName = info.input();
            final UUID targetId = playerManager.getPlayerIdByName(targetName);
            if (targetId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.UNKNOWN_PLAYER.get(),
                        Placeholder.parsed("player", targetName)
                ));

            if (!player.getBlockedPlayers().contains(targetId))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLAYER_NOT_BLOCKED.get()
                ));

            return targetName;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.<Collection<String>>supplyAsync(() -> {
                        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
                        final PRPlayer chatPlayer = playerManager.getFromCache(player.getUniqueId());
                        if (chatPlayer == null)
                            return Collections.emptyList();

                        return chatPlayer.getBlockedPlayers()
                                .stream()
                                .map(playerManager::getPlayerNameById)
                                .filter(Objects::nonNull)
                                .toList();
                    })
                    .exceptionally(ex -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.COMMAND_ARGUMENTS,
                                "Failed to replace suggestions for a command",
                                ex
                        );
                        return List.of();
                    });
        }));
    }
}
