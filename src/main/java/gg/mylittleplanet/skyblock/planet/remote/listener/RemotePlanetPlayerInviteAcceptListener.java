package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteAcceptEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerInviteAcceptEvent.class)
public class RemotePlanetPlayerInviteAcceptListener implements Listener, EventSubscriber<RemotePlanetPlayerInviteAcceptEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteAcceptEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID inviteRecipientId = invite.getRecipientId();
        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
        final UUID inviteSenderId = invite.getSenderId();
        final String inviteSenderName = playerManager.getPlayerNameById(inviteSenderId);
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();

        // if this server doesn't have the planet loaded, just notify the members of the planet on this server
        if (!event.getInstanceId().equals(MLPConfig.SERVER_ID.getValue())) {
            this.notifyOnlineMemebers(remotePlanetData, playerId, inviteSenderName, inviteRecipientName);
            return;
        }

        final Player sender = Bukkit.getPlayer(playerId);

        final PlanetData planetData = planetDataManager.get(invite.getPlanetId());
        final UUID planetId = planetData.getPlanetId();

        if (planetInvitesManager.removeFromList(planetId, invite.getRecipientId())) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_JOIN_SUCCESS.getValue(),
                    Placeholder.parsed("planet_owner", planetManager.getPlanetOwnerName(planetId))
            ));
            sounds.get("planet-join-success").play(sender);

            planetData.getMembers().add(inviteRecipientId);

            planetDataManager.saveValue(planetData);

            planetInvitesManager.saveAction();

            this.notifyOnlineMemebers(remotePlanetData, playerId, inviteSenderName, inviteRecipientName);
        } else {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_NOT_FOUND.getValue(),
                    Placeholder.parsed("planet_owner", planetManager.getPlanetOwnerName(planetId))
            ));
            sounds.get("planet-invite-not-found").play(sender);
            INSTANCE.getLogger().severe("Failed to remove invite for planet: " + planetId + " for player: " + playerId);
        }
    }

    private void notifyOnlineMemebers(RemotePlanetData remotePlanetData, UUID playerId, String inviteSenderName, String inviteRecipientName) {
        final Set<UUID> members = remotePlanetData.getMembers(true);

        members.stream()
                .filter(uuid -> !playerId.equals(uuid))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_INVITE_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", inviteSenderName),
                            Placeholder.parsed("invited_player", inviteRecipientName)
                    ));
                    sounds.get("planet-invite-notify-members").play(member);
                });
    }
}