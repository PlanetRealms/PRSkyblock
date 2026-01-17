package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetDeInviteCmdExecutor.handleDeInvite;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetDeInviteCmdExecutor.notifyMembersAboutInviteRemove;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerInviteRemoveEvent.class)
public class RemotePlanetPlayerInviteRemoveListener implements PlanetEventSubscriber<RemotePlanetPlayerInviteRemoveEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerInviteRemoveEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        final UUID inviteRecipientId = invite.getRecipientId();
        final Player recipient = Bukkit.getPlayer(inviteRecipientId);
        if (recipient != null) {
            // load the invites for the recipient on this server again to reflect the removal of the invite
            planetInvitesManager.loadInvitesForRecipient(inviteRecipientId);
        }

        final String targetServer = event.getRemoteServer();

        // if this server doesn't have the planet loaded, just notify the members of the planet on this server
        if (!targetServer.equals(INSTANCE.getServerId())) {
            final String inviteRecipientName = playerManager.getPlayerNameByIdSafe(inviteRecipientId);
            final UUID inviteSenderId = invite.getSenderId();

            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

            notifyMembersAboutInviteRemove(
                    remotePlanetData.getMembersUUIDs(true),
                    inviteSenderId,
                    inviteRecipientName,
                    false
            );

            return;
        }

        // if the planet is loaded on this server, handle the invite removal here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handleDeInvite(planetData, invite);
    }
}