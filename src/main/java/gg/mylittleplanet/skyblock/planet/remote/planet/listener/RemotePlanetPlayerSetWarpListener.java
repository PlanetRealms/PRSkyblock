package gg.mylittleplanet.skyblock.planet.remote.planet.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.RemotePlanetPlayerSetWarpEvent;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutWarpSet;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerSetWarpEvent.class)
public class RemotePlanetPlayerSetWarpListener implements Listener, EventSubscriber<RemotePlanetPlayerSetWarpEvent> {

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerSetWarpEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();

        final Set<UUID> members = remotePlanetData.getMembers(true);
        notifyMembersAboutWarpSet(members, playerId, event.getPlanetWarp());
    }
}