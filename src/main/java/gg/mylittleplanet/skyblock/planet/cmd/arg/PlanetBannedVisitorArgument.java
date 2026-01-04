package gg.mylittleplanet.skyblock.planet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBannedVisitorArgument extends CustomArgument<UUID, String> {

    public PlanetBannedVisitorArgument() {
        super(new StringArgument("planetBannedVisitor"), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "planet-not-created"))
                return null;

            final String bannedVisitorName = info.input();
            final UUID bannedVisitorId = INSTANCE.getPlayerManager().getPlayerIdByName(bannedVisitorName);

            if (bannedVisitorId == null)
                throw CustomArgumentException.fromAdventureComponent(
                        ColorUtils.color(
                                MLPMessages.UNKNOWN_PLAYER.get(),
                                Placeholder.parsed("player", bannedVisitorName)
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
            final Set<UUID> bannedVisitors = planetData.getBannedVisitors();

            if (!bannedVisitors.contains(bannedVisitorId)) {
                INSTANCE.getSounds().get("planet-not-banned-visitor").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_NOT_BANNED_VISITOR.get(),
                        Placeholder.parsed("player", bannedVisitorName)
                ));
            }

            return bannedVisitorId;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.supplyAsync(() -> {
                final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());

                final RemotePlanetData planetData = INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false);
                if (planetData == null)
                    return Collections.emptyList();

                final Set<UUID> bannedVisitors = planetData.getBannedVisitors();
                return bannedVisitors.stream()
                        .map(INSTANCE.getPlayerManager()::getPlayerNameById)
                        .filter(Objects::nonNull)
                        .sorted()
                        .toList();
            });
        }));
    }
}
