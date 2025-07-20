package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteSentEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutInviteSent;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifySenderAndRecipientAboutInvite;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerInviteSentEvent.class)
public class RemotePlanetPlayerInviteSentListener implements Listener, EventSubscriber<RemotePlanetPlayerInviteSentEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteSentEvent event) {
        final PlanetInvite invite = event.getInvite();
        final RemotePlanetData remotePlanetData = event.getPlanetData();
        final UUID inviteRecipientId = invite.getRecipientId();
        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
        final UUID inviteSenderId = invite.getSenderId();
        final String inviteSenderName = playerManager.getPlayerNameById(inviteSenderId);
        final UUID planetId = remotePlanetData.getPlanetId();

        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            // if this server doesn't have the planet loaded, just notify the members of the planet on this server
            final Set<UUID> members = remotePlanetData.getMembers(true);
            notifyMembersAboutInviteSent(
                    members,
                    inviteSenderId,
                    inviteRecipientName
            );
            return;
        }

        notifyMembersAboutInviteSent(
                remotePlanetData.getMembers(true),
                inviteSenderId,
                inviteRecipientName
        );

        notifySenderAndRecipientAboutInvite(
                inviteSenderId,
                inviteRecipientId,
                planetId
        );

        // add it to the cache in all remote servers so it's up to date
        planetInvitesManager.addToList(remotePlanetData.getPlanetId(), invite);
        planetInvitesManager.saveAction();
    }
}