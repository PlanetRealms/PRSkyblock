package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetInviteCmdExecutor.handleInviteSend;

@MLPRemoteListener(RemotePlanetPlayerInviteSentEvent.class)
public class RemotePlanetPlayerInviteSentListener implements PlanetEventSubscriber<RemotePlanetPlayerInviteSentEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerInviteSentEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        switch (event.getHandlingType()) {
            case LOAD_INVITES_FOR_RECIPIENT -> {
                if (Bukkit.getPlayer(invite.getSenderId()) != null)
                    planetInvitesManager.loadInvitesForSender(invite.getSenderId());
                planetInvitesManager.loadInvitesForRecipient(invite.getRecipientId());
            }
            case SEND_INVITE -> {
                // if the planet is loaded on this server, handle the invite send here
                final PlanetData planetData = planetDataManager.getFromCache(planetId);
                handleInviteSend(
                        planetData,
                        invite
                );
            }
        }
    }
}