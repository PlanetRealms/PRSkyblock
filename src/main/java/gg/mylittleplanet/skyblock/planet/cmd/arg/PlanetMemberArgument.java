package gg.mylittleplanet.skyblock.planet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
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
                        MLPMessages.PLAYER_COMMAND_ONLY.getValue()
                ));

            final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
            if (cooldownManager.handleActionCooldown(bukkitPlayer, "planet-not-created"))
                return null;

            final String planetMemberName = info.input();
            final UUID planetMemberId = INSTANCE.getPlayerManager().getPlayerIdByName(planetMemberName);

            if (planetMemberId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.UNKNOWN_PLAYER.getValue(),
                        Placeholder.parsed("player", planetMemberName)
                ));

            final UUID playerId = bukkitPlayer.getUniqueId();
            final MLPPlayer player = INSTANCE.getPlayerManager().get(playerId);
            final UUID planetId = INSTANCE.getPlanetManager().getPlanetIdForPlayer(player);

            final Set<UUID> planetMembers = INSTANCE.getPlanetManager().getPlanetMembers(planetId, includeOwner);
            // planet is not created
            if (planetMembers == null) {
                cooldownManager.addActionCooldown(bukkitPlayer, "planet-not-created", 5000);
                INSTANCE.getSounds().get("planet-not-created").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_NOT_CREATED.getValue()
                ));
            }

            if (!planetMembers.contains(planetMemberId)) {
                INSTANCE.getSounds().get("planet-player-not-member").play(bukkitPlayer);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_PLAYER_NOT_MEMBER.getValue(),
                        Placeholder.parsed("player", planetMemberName)
                ));
            }

            return planetMemberId;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.supplyAsync(() -> {
                final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().get(player.getUniqueId());
                final UUID planetId = INSTANCE.getPlanetManager().getPlanetIdForPlayer(mlpPlayer);

                final Set<UUID> planetMembers = INSTANCE.getPlanetManager().getPlanetMembers(planetId, includeOwner);
                if (planetMembers == null || planetMembers.isEmpty())
                    return Collections.emptyList();

                return planetMembers.stream()
                        .map(INSTANCE.getPlayerManager()::getPlayerNameById)
                        .filter(Objects::nonNull)
                        .sorted()
                        .toList();
            });
        }));
    }
}
