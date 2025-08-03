package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetMemberSettingChangeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPRemoteListener(eventType = RemotePlanetMemberSettingChangeEvent.class)
public class RemotePlanetMemberSettingChangeListener implements EventSubscriber<RemotePlanetMemberSettingChangeEvent> {
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();

    @Override
    public void onEvent(@NotNull RemotePlanetMemberSettingChangeEvent event) {
        final UUID memberId = event.getMemberId();
        final UUID planetId = event.getPlanetId();
        final PlanetMemberSettingImpl setting = event.getSetting();

        if (!planetDataManager.has(planetId)) return;

        final PlanetData planetData = planetDataManager.get(planetId);
        final PlanetMember member = planetData.getMember(memberId);

        // we want to update the value here so it's up to date with the data from the remote server
        // where the change was initiated from
        member.getSetting(setting).setValue(event.getValue());
    }
}