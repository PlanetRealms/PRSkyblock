package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetDeInviteCmdExecutor.handleDeInvite;

@MLPRemoteListener(RemotePlanetPlayerInviteRemoveEvent.class)
public class RemotePlanetPlayerInviteRemoveListener implements PlanetEventSubscriber<RemotePlanetPlayerInviteRemoveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerInviteRemoveEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        final UUID inviteRecipientId = invite.getRecipientId();

        switch (event.getHandlingType()) {
            case LOAD_INVITES_FOR_RECIPIENT ->
                planetInvitesManager.loadInvitesForRecipient(inviteRecipientId);
            case REMOVE_INVITE -> {
                final PlanetData planetData = planetDataManager.getFromCache(planetId);
                handleDeInvite(planetData, invite);
            }
        }
    }
}