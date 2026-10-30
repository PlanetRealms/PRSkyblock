package com.planetrealms.skyblock.planet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
                        PRMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "planet-not-created"))
                return null;

            final String planetMemberName = info.input();
            final UUID planetMemberId = INSTANCE.getPlayerManager().getPlayerIdByName(planetMemberName);

            if (planetMemberId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.UNKNOWN_PLAYER.get(),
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
                        PRMessages.PLANET_NOT_CREATED.get()
                ));
            }
            // The owner counts as a member, but is not accepted for every command.
            if (!planetData.isMember(planetMemberId)
                    || (!includeOwner && planetData.getPlanetId().equals(planetMemberId))) {
                INSTANCE.getSounds().get("planet-player-not-member").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLANET_PLAYER_NOT_MEMBER.get(),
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
