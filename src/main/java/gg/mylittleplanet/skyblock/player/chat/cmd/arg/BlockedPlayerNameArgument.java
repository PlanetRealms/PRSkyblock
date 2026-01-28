package gg.mylittleplanet.skyblock.player.chat.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Custom argument containing all blocked player names from a player.
 * Player name is known if it exists in the database.
 */
public class BlockedPlayerNameArgument extends CustomArgument<String, String> {

    public BlockedPlayerNameArgument(@NotNull String nodeName) {
        super(new StringArgument(nodeName), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
            final MLPPlayer player = playerManager.getFromCache(bukkitPlayer.getUniqueId());

            final String targetName = info.input();
            final UUID targetId = playerManager.getPlayerIdByName(targetName);
            if (targetId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.UNKNOWN_PLAYER.get(),
                        Placeholder.parsed("player", targetName)
                ));

            if (!player.getBlockedPlayers().contains(targetId))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_NOT_BLOCKED.get()
                ));

            return targetName;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.<Collection<String>>supplyAsync(() -> {
                        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                        final MLPPlayer chatPlayer = playerManager.getFromCache(player.getUniqueId());
                        if (chatPlayer == null)
                            return Collections.emptyList();

                        return chatPlayer.getBlockedPlayers()
                                .stream()
                                .map(playerManager::getPlayerNameById)
                                .filter(Objects::nonNull)
                                .toList();
                    })
                    .exceptionally(ex -> {
                        ErrorLog.unexpectedError(
                                DebugSourceImpl.COMMAND_ARGUMENTS,
                                "Failed to replace suggestions for a command",
                                ex
                        );
                        return List.of();
                    });
        }));
    }
}
