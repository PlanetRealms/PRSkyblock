package com.planetrealms.skyblock.planet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Custom argument for specifying a name of a player who has been invited to a planet.
 * This argument checks if the player has sent an invite to the specified player and provides suggestions
 * for sent invites.
 */
public class PlanetSentInviteArgument extends CustomArgument<PlanetInvite, String> {

    public PlanetSentInviteArgument() {
        super(new StringArgument("invitedPlayer"), info -> {
            if (!(info.sender() instanceof Player player))
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLAYER_COMMAND_ONLY.get()
                ));

            final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

            final UUID senderId = player.getUniqueId();

            final String invitedPlayerName = info.input();
            final UUID invitedPlayerId = playerManager.getPlayerIdByName(invitedPlayerName);

            if (invitedPlayerId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.UNKNOWN_PLAYER.get(),
                        Placeholder.parsed("player", invitedPlayerName)
                ));

            final var sentInvites = INSTANCE.getPlanetInvitesManager().getInvitesForSender(senderId);
            return sentInvites.stream()
                    .filter(invite -> invite.getRecipientId().equals(invitedPlayerId))
                    .findAny()
                    .orElseThrow(() -> {
                        System.out.println("INVITE NOT SENT 1 - no invite found for senderId: " + senderId + " and invitedPlayerId: " + invitedPlayerId);
                        INSTANCE.getSounds().get("planet-sent-invite-not-found").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                PRMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                                Placeholder.parsed("player", invitedPlayerName)
                        ));
                    });
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.<Collection<String>>supplyAsync(() ->
                            INSTANCE.getPlanetInvitesManager().getInvitesForSender(player.getUniqueId()).stream()
                                    .map(invite ->
                                            INSTANCE.getPlayerManager().getPlayerNameById(invite.getRecipientId())
                                    )
                                    .filter(Objects::nonNull)
                                    .toList()
                    )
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
