package com.planetrealms.skyblock.planet.remote.listener.player.invite;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.invite.RemotePlanetInviteModificationEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetInviteModificationEvent.class)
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