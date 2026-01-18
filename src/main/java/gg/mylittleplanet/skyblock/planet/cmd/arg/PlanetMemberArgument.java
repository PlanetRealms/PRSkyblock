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

/**
 * Custom argument for specifying a member of a planet.
 * This argument checks if the player is a member of the planet and provides suggestions for valid members.
 */
public class PlanetMemberArgument extends CustomArgument<UUID, String> {

    /**
     * Constructs a new PlanetMemberArgument.
     *
     * @param includeOwner Whether to allow to input the planet owner as well
     */
    public PlanetMemberArgument(boolean includeOwner) {
        super(new StringArgument("planetMember"), info -> {
            if (!(info.sender() instanceof Player bukkitPlayer))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "planet-not-created"))
                return null;

            final String planetMemberName = info.input();
            final UUID planetMemberId = INSTANCE.getPlayerManager().getPlayerIdByName(planetMemberName);

            if (planetMemberId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.UNKNOWN_PLAYER.get(),
                        Placeholder.parsed("player", planetMemberName)
                ));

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
            final Set<UUID> planetMembers = planetData.getMembersUUIDs(includeOwner);

            if (!planetMembers.contains(planetMemberId)) {
                INSTANCE.getSounds().get("planet-player-not-member").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_PLAYER_NOT_MEMBER.get(),
                        Placeholder.parsed("player", planetMemberName)
                ));
            }

            return planetMemberId;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.<Collection<String>>supplyAsync(() -> {
                        final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());

                        final RemotePlanetData planetData = INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false);
                        if (planetData == null)
                            return Collections.emptyList();

                        final Set<UUID> planetMembers = planetData.getMembersUUIDs(includeOwner);

                        return planetMembers.stream()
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
