package gg.mylittleplanet.skyblock.player.home.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.cmd.ListHomesCommand;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerHomeArgument extends CustomArgument<PlayerHome, String> {

    public PlayerHomeArgument() {
        super(new StringArgument("home"), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "no-player-homes"))
                return null;

            final String homeName = info.input();
            final UUID playerId = bukkitPlayer.getUniqueId();
            final MLPPlayer player = INSTANCE.getPlayerManager().getFromCache(playerId);

            final Set<PlayerHome> homes = player.getHomes();

            // either no homes created or planet is not created
            if (homes.isEmpty()) {
                cooldownManager.addActionCooldown(bukkitPlayer, "no-player-homes", 3000);
                INSTANCE.getSounds().get("player-no-homes").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_NO_HOMES.get()
                ));
            }

            final PlayerHome playerHome = player.getHome(homeName);

            if (playerHome == null) {
                cooldownManager.addActionCooldown(bukkitPlayer, "no-player-homes", 1000);

                INSTANCE.getSounds().get("player-home-not-found").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_HOME_NOT_FOUND.get(),
                        Placeholder.parsed("home", homeName),
                        Placeholder.component("homes_list", ListHomesCommand.getHomeListEntries(homes))
                ));
            }

            return playerHome;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.<Collection<String>>supplyAsync(() -> {
                        final UUID playerId = player.getUniqueId();
                        final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(playerId);

                        final Set<PlayerHome> homes = mlpPlayer.getHomes();
                        if (homes.isEmpty())
                            return Collections.emptyList();

                        return homes.stream()
                                .map(PlayerHome::getName)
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
