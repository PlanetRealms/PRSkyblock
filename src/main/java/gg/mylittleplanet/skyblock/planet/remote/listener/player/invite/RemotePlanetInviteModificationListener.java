package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetInviteModificationEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetInviteModificationEvent.class)
public class RemotePlanetInviteModificationListener implements PlanetEventSubscriber<RemotePlanetInviteModificationEvent> {
    private final PlanetInvitesManager invitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetInviteModificationEvent event) {
        final PlanetInvite invite = event.getInvite();

        switch (event.getModificationType()) {
            case REMOVAL -> invitesManager.removeFromCache(invite);
            case ADDITION -> invitesManager.addToCache(invite);
        }
    }
}