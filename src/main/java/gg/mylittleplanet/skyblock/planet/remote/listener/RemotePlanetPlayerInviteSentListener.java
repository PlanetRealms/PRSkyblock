package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteSentEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.*;

@MLPRemoteListener(eventType = RemotePlanetPlayerInviteSentEvent.class)
public class RemotePlanetPlayerInviteSentListener implements EventSubscriber<RemotePlanetPlayerInviteSentEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteSentEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        final UUID inviteRecipientId = invite.getRecipientId();

        handleRecipientInviteReceive(
                inviteRecipientId,
                planetId
        );

        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
            final Set<UUID> members = remotePlanetData.getMembers(true);
            final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
            final UUID inviteSenderId = invite.getSenderId();

            notifyMembersAboutInviteSent(
                    members,
                    inviteSenderId,
                    inviteRecipientName
            );

            return;
        }

        final PlanetInstance planetInstance = planetManager.get(planetId);
        handleInviteSend(
                planetInstance.getPlanetData(),
                invite
        );
    }
}