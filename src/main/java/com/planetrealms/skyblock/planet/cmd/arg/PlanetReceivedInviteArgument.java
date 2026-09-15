package com.planetrealms.skyblock.planet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
                        PRMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final String planetOwnerName = info.input();
            final UUID planetOwnerId = INSTANCE.getPlayerManager().getPlayerIdByName(planetOwnerName);

            if (planetOwnerId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.UNKNOWN_PLAYER.get(),
                        Placeholder.parsed("player", planetOwnerName)
                ));

            final var receivedInvites = INSTANCE.getPlanetInvitesManager().getInvitesForRecipient(player.getUniqueId());
            return receivedInvites.stream()
                    .filter(invite -> invite.getSenderId().equals(planetOwnerId))
                    .findAny()
                    .orElseThrow(() -> {
                        INSTANCE.getSounds().get("planet-received-invite-not-found").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                PRMessages.PLANET_RECEIVED_INVITE_NOT_FOUND.get(),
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
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.COMMAND_ARGUMENTS,
                                "Failed to replace suggestions for planet received invite argument",
                                ex
                        );
                        return List.of();
                    });
        }));
    }
}
