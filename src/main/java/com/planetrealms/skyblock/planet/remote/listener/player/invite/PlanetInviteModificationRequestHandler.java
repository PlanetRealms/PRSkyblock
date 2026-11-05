package com.planetrealms.skyblock.planet.remote.listener.player.invite;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetInviteModificationRequest;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetInviteModificationRequest.class)
public class PlanetInviteModificationRequestHandler implements NotificationHandler<PlanetInviteModificationRequest> {
    private final PlanetInvitesManager invitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public void handle(@NotNull PlanetInviteModificationRequest event) {
        final PlanetInvite invite = event.getInvite();

        switch (event.getModificationType()) {
            case REMOVAL -> invitesManager.removeFromCache(invite);
            case ADDITION -> invitesManager.addToCache(invite);
        }
    }
}