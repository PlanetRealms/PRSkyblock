package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.*;

@MLPRemoteListener(eventType = RemotePlanetPlayerInviteRemoveEvent.class)
public class RemotePlanetPlayerInviteRemoveListener implements EventSubscriber<RemotePlanetPlayerInviteRemoveEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteRemoveEvent event) {
        final PlanetInvite invite = event.getInvite();

        final UUID inviteRecipientId = invite.getRecipientId();
        final Player recipient = Bukkit.getPlayer(inviteRecipientId);
        System.out.println("RECIPIENT = " + recipient);
        if (recipient != null) {
            // load the invites for the recipient on this server again to reflect the removal
            planetInvitesManager.loadInvitesForRecipient(inviteRecipientId);
        }

        System.out.println("IS INCORRECT SERVER = " + !event.getRemoteServer().equals(INSTANCE.getServerId()));
        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
            final UUID inviteSenderId = invite.getSenderId();

            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), event.getPlanetId());

            // if this server doesn't have the planet loaded, just notify the members of the planet on this server
            notifyMembersAboutInviteRemove(
                    remotePlanetData.getMembers(true),
                    inviteSenderId,
                    inviteRecipientName
            );

            return;
        }

        final PlanetInstance planetInstance = planetManager.get(event.getPlanetId());
        handleDeInvite(planetInstance.getPlanetData(), invite);
    }
}