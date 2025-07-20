package gg.mylittleplanet.skyblock.planet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetSentInvitationArgument extends CustomArgument<PlanetInvite, String> {

    // currently only allows to retrieve invites sent by the player. Not for the whole planet
    public PlanetSentInvitationArgument() {
        super(new StringArgument("invitedPlayer"), info -> {
            if (!(info.sender() instanceof Player player))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.getValue()
                ));

            final UUID senderId = player.getUniqueId();
            final String planetOwnerName = info.input();
            final UUID planetOwnerId = INSTANCE.getPlayerManager().getPlayerIdByName(planetOwnerName);

            if (planetOwnerId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.UNKNOWN_PLAYER.getValue(),
                        Placeholder.parsed("player", planetOwnerName)
                ));

            // Check if the player has an invite from this planet owner
            final List<PlanetInvite> planetInvites = INSTANCE.getPlanetInvitesManager().get(planetOwnerId);
            if (planetInvites == null) {
                INSTANCE.getSounds().get("planet-invite-not-found").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_INVITE_NOT_FOUND.getValue(),
                        Placeholder.parsed("player", planetOwnerName)
                ));
            }

            return planetInvites.stream()
                    .filter(planetInvite -> planetInvite.getSenderId().equals(senderId))
                    .findAny()
                    .orElseThrow(() -> {
                        INSTANCE.getSounds().get("planet-invite-not-found").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.PLANET_INVITE_NOT_FOUND.getValue(),
                                Placeholder.parsed("player", planetOwnerName)
                        ));
                    });
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.supplyAsync(() ->
                    INSTANCE.getPlanetInvitesManager().getInvitesForPlayer(player.getUniqueId()).stream()
                            .map(planetId ->
                                    INSTANCE.getPlayerManager().getPlayerNameById(planetId)
                            )
                            .filter(Objects::nonNull)
                            .toList());
        }));
    }
}
