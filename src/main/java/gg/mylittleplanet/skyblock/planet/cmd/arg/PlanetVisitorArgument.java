package gg.mylittleplanet.skyblock.planet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetVisitorArgument extends CustomArgument<UUID, String> {

    public PlanetVisitorArgument() {
        super(new StringArgument("planetVisitor"), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "planet-not-created"))
                return null;

            final String planetVisitorName = info.input();
            final UUID planetVisitorId = INSTANCE.getPlayerManager().getPlayerIdByName(planetVisitorName);

            if (planetVisitorId == null)
                throw CustomArgumentException.fromAdventureComponent(
                        ColorUtils.color(
                                MLPMessages.UNKNOWN_PLAYER.get(),
                                Placeholder.parsed("player", planetVisitorName)
                        )
                );

            final UUID playerId = bukkitPlayer.getUniqueId();
            final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(playerId);

            final RemotePlanetData planetData = INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false);
            // planet is not created
            if (planetData == null) {
                cooldownManager.addActionCooldown(bukkitPlayer, "planet-not-created", 5000);
                INSTANCE.getSounds().get("planet-not-created").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_NOT_CREATED.get()
                ));
            }
            final Set<UUID> planetVisitors = planetData.getVisitorsUUIDs();

            if (!planetVisitors.contains(planetVisitorId)) {
                INSTANCE.getSounds().get("planet-player-not-visitor").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_PLAYER_NOT_VISITOR.get(),
                        Placeholder.parsed("player", planetVisitorName)
                ));
            }

            return planetVisitorId;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.<Collection<String>>supplyAsync(() -> {
                        final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());

                        final RemotePlanetData planetData = INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false);
                        if (planetData == null)
                            return Collections.emptyList();

                        final Set<UUID> planetVisitors = planetData.getVisitorsUUIDs();
                        return planetVisitors.stream()
                                .map(INSTANCE.getPlayerManager()::getPlayerNameById)
                                .filter(Objects::nonNull)
                                .sorted()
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
