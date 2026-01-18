package gg.mylittleplanet.skyblock.planet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Custom argument for specifying a name of owner of a planet from which the player has received an invite.
 * This argument checks if the player has an invite from the specified planet owner and provides suggestions
 * for received invites.
 */
public class PlanetReceivedInviteArgument extends CustomArgument<PlanetInvite, String> {

    public PlanetReceivedInviteArgument() {
        super(new StringArgument("planetOwner"), info -> {
            if (!(info.sender() instanceof Player player))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final String planetOwnerName = info.input();
            final UUID planetOwnerId = INSTANCE.getPlayerManager().getPlayerIdByName(planetOwnerName);

            if (planetOwnerId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.UNKNOWN_PLAYER.get(),
                        Placeholder.parsed("player", planetOwnerName)
                ));

            // Check if the player has an invite from this planet owner
            final List<PlanetInvite> planetInvites = INSTANCE.getPlanetInvitesManager().get(planetOwnerId);

            if (planetInvites == null) {
                INSTANCE.getSounds().get("planet-received-invite-not-found").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_RECEIVED_INVITE_NOT_FOUND.get(),
                        Placeholder.parsed("player", planetOwnerName)
                ));
            }

            return planetInvites.stream()
                    .filter(planetInvite -> planetInvite.getRecipientId().equals(player.getUniqueId()))
                    .findAny()
                    .orElseThrow(() -> {
                        INSTANCE.getSounds().get("planet-received-invite-not-found").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.PLANET_RECEIVED_INVITE_NOT_FOUND.get(),
                                Placeholder.parsed("player", planetOwnerName)
                        ));
                    });
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.<Collection<String>>supplyAsync(() ->
                            INSTANCE.getPlanetInvitesManager().getInvitesForRecipient(player.getUniqueId()).stream()
                                    .map(invite ->
                                            INSTANCE.getPlayerManager().getPlayerNameById(invite.getSenderId())
                                    )
                                    .filter(Objects::nonNull)
                                    .toList()
                    )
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
