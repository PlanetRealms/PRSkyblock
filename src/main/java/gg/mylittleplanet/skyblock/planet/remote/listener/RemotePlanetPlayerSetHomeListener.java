package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerSetHomeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutHomeSet;

@MLPRemoteListener(eventType = RemotePlanetPlayerSetHomeEvent.class)
public class RemotePlanetPlayerSetHomeListener implements EventSubscriber<RemotePlanetPlayerSetHomeEvent> {

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerSetHomeEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();

        final Set<UUID> members = remotePlanetData.getMembers(true);
        notifyMembersAboutHomeSet(members, playerId, event.getPlanetHome());
    }
}