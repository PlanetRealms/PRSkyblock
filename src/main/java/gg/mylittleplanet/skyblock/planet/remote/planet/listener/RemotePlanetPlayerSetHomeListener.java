package gg.mylittleplanet.skyblock.planet.remote.planet.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.RemotePlanetPlayerSetHomeEvent;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutHomeSet;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerSetHomeEvent.class)
public class RemotePlanetPlayerSetHomeListener implements Listener, EventSubscriber<RemotePlanetPlayerSetHomeEvent> {

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerSetHomeEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();

        final Set<UUID> members = remotePlanetData.getMembers(true);
        notifyMembersAboutHomeSet(members, playerId, event.getPlanetHome());
    }
}