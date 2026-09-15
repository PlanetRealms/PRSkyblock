package com.planetrealms.skyblock.player.home.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.skyblock.player.home.cmd.ListHomesCommand;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerHomeArgument extends CustomArgument<PlayerHome, String> {

    public PlayerHomeArgument() {
        super(new StringArgument("home"), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "no-player-homes"))
                return null;

            final String homeName = info.input();
            final UUID playerId = bukkitPlayer.getUniqueId();
            final PRPlayer player = INSTANCE.getPlayerManager().getFromCache(playerId);

            final Set<PlayerHome> homes = player.getHomes();

            // either no homes created or planet is not created
            if (homes.isEmpty()) {
                cooldownManager.addActionCooldown(bukkitPlayer, "no-player-homes", 3000);
                INSTANCE.getSounds().get("player-no-homes").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLAYER_NO_HOMES.get()
                ));
            }

            final PlayerHome playerHome = player.getHome(homeName);

            if (playerHome == null) {
                cooldownManager.addActionCooldown(bukkitPlayer, "no-player-homes", 1000);

                INSTANCE.getSounds().get("player-home-not-found").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLAYER_HOME_NOT_FOUND.get(),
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
                        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(playerId);

                        final Set<PlayerHome> homes = prPlayer.getHomes();
                        if (homes.isEmpty())
                            return Collections.emptyList();

                        return homes.stream()
                                .map(PlayerHome::getName)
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
