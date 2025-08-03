package gg.mylittleplanet.skyblock.planet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
                        MLPMessages.PLAYER_COMMAND_ONLY.getValue()
                ));

            final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

            final UUID senderId = player.getUniqueId();
            // FIXME this can do a db call!
            final MLPPlayer sender = playerManager.get(senderId);

            final UUID planetId = INSTANCE.getPlanetManager().getPlanetIdForPlayer(sender);
            final PlanetData planetData = INSTANCE.getPlanetDataManager().get(planetId);

            if (planetData == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_NOT_CREATED.getValue()
                ));

            final String invitedPlayerName = info.input();
            final UUID invitedPlayerId = playerManager.getPlayerIdByName(invitedPlayerName);

            if (invitedPlayerId == null)
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.UNKNOWN_PLAYER.getValue(),
                        Placeholder.parsed("player", invitedPlayerName)
                ));

            final List<PlanetInvite> planetInvites = INSTANCE.getPlanetInvitesManager().get(planetData.getPlanetId());
            if (planetInvites == null) {
                INSTANCE.getSounds().get("planet-sent-invite-not-found").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.getValue(),
                        Placeholder.parsed("player", invitedPlayerName)
                ));
            }

            return planetInvites.stream()
                    .filter(planetInvite -> planetInvite.getSenderId().equals(senderId)
                            && planetInvite.getRecipientId().equals(invitedPlayerId)
                    )
                    .findAny()
                    .orElseThrow(() -> {
                        INSTANCE.getSounds().get("planet-sent-invite-not-found").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.getValue(),
                                Placeholder.parsed("player", invitedPlayerName)
                        ));
                    });
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollectionAsync(info -> {
            if (!(info.sender() instanceof Player player))
                return CompletableFuture.completedFuture(Collections.emptyList());

            return CompletableFuture.supplyAsync(() ->
                    INSTANCE.getPlanetInvitesManager().getInvitesForSender(player.getUniqueId()).stream()
                            .map(invite ->
                                    INSTANCE.getPlayerManager().getPlayerNameById(invite.getRecipientId())
                            )
                            .filter(Objects::nonNull)
                            .toList());
        }));
    }
}
