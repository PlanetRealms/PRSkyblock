package gg.mylittleplanet.skyblock.planet.remote.listener.skills;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.skills.RemotePlanetSkillLevelUpEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.points.PlanetPointsUtils.notifyMembersAboutLevelUp;

// FIXME this!
@MLPRemoteListener(RemotePlanetSkillLevelUpEvent.class)
public class RemotePlanetSkillLevelUpListener implements PlanetEventSubscriber<RemotePlanetSkillLevelUpEvent> {

    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetSkillLevelUpEvent event) {
        final RemotePlanetData data = this.remotePlanetManager.getPlanetDataByPlanetId(event.getOriginServerId(), event.getPlanetId());
        notifyMembersAboutLevelUp(
                data.getPlanetId(),
                data.getMembersUUIDs(true),
                event.getSkillType(),
                event.getSubtype(),
                event.getNewLevel()
        );
    }
}
