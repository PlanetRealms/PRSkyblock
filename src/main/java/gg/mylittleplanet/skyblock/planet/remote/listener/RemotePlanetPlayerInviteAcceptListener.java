package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteAcceptEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.handleInviteAccept;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutInviteAccept;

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

        // if this server doesn't have the planet loaded, just notify the members of the planet on this server
        if (!event.getInstanceId().equals(INSTANCE.getServerId())) {
            final RemotePlanetData remotePlanetData = event.getPlanetData();
            final String planetOwnerName = planetManager.getPlanetOwnerName(invite.getPlanetId());

            notifyMembersAboutInviteAccept(remotePlanetData.getMembers(true), invite.getSenderId(), planetOwnerName);
            return;
        }

        final PlanetData planetData = planetDataManager.get(invite.getPlanetId());

        handleInviteAccept(planetData, invite);
    }
}