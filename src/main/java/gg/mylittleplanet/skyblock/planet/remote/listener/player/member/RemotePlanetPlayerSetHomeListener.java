package gg.mylittleplanet.skyblock.planet.remote.listener.player.member;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerSetHomeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetSetHomeCmdExecutor.notifyMembersAboutHomeSet;

// FIXME this!
@MLPRemoteListener(RemotePlanetPlayerSetHomeEvent.class)
public class RemotePlanetPlayerSetHomeListener implements PlanetEventSubscriber<RemotePlanetPlayerSetHomeEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerSetHomeEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getOriginServerId(), event.getPlanetId());

        final Set<UUID> members = remotePlanetData.getMembersUUIDs(true);
        notifyMembersAboutHomeSet(members, playerId, event.getHomeLocation(), false);
    }
}