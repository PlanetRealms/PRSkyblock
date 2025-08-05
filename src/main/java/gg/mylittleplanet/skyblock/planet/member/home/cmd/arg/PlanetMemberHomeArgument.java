package gg.mylittleplanet.skyblock.planet.member.home.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.home.PlanetMemberHome;
import gg.mylittleplanet.skyblock.planet.member.home.cmd.ListHomesCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetMemberHomeArgument extends CustomArgument<PlanetMemberHome, String> {

    public PlanetMemberHomeArgument() {
        super(new StringArgument("home"), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.getValue()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "no-player-homes"))
                return null;

            final String homeName = info.input();
            final UUID playerId = bukkitPlayer.getUniqueId();
            final MLPPlayer player = INSTANCE.getPlayerManager().get(playerId);
            final UUID planetId = INSTANCE.getPlanetManager().getPlanetIdForPlayer(player);

            final PlanetManager planetManager = INSTANCE.getPlanetManager();
            final List<PlanetMemberHome> homes = planetManager.getPlayerPlanetHomes(planetId, playerId);

            // either no homes created or planet is not created
            if (homes == null) {
                cooldownManager.addActionCooldown(bukkitPlayer, "no-player-homes", 3000);
                INSTANCE.getSounds().get("player-no-homes").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_NO_HOMES.getValue()
                ));
            }

            final PlanetMemberHome planetMemberHome = homes.stream()
                    .filter(home -> home.getName().equalsIgnoreCase(homeName))
                    .findFirst()
                    .orElse(null);

            if (planetMemberHome == null) {
                cooldownManager.addActionCooldown(bukkitPlayer, "no-player-homes", 1000);
                INSTANCE.getSounds().get("player-home-not-found").play(bukkitPlayer);
                final CustomArgumentException exception = CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_HOME_NOT_FOUND.getValue(),
                        Placeholder.parsed("home", homeName)
                ));
                ListHomesCommand.listHomes(bukkitPlayer, homes);
                throw exception;
            }

            return planetMemberHome;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.supplyAsync(() -> {
                final UUID playerId = player.getUniqueId();
                final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().get(playerId);
                final UUID planetId = INSTANCE.getPlanetManager().getPlanetIdForPlayer(mlpPlayer);

                final PlanetManager planetManager = INSTANCE.getPlanetManager();
                final List<PlanetMemberHome> homes = planetManager.getPlayerPlanetHomes(planetId, playerId);
                if (homes == null || homes.isEmpty())
                    return Collections.emptyList();

                return homes.stream()
                        .map(PlanetMemberHome::getName)
                        .toList();
            });
        }));
    }
}
