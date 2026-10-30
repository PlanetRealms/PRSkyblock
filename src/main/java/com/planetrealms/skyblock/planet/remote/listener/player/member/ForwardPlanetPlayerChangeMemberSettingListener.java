package com.planetrealms.skyblock.planet.remote.listener.player.member;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.member.ForwardPlanetPlayerChangeMemberSettingEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetPlayerChangeMemberSettingEvent.class)
public class ForwardPlanetPlayerChangeMemberSettingListener
        implements PlanetEventSubscriber<ForwardPlanetPlayerChangeMemberSettingEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetPlayerChangeMemberSettingEvent event) {
        final PlanetData planetData = planetDataManager.getFromCache(event.getPlanetId());
        if (planetData == null)
            return;

        final PlanetMember member = planetData.getMembers().get(event.getMemberId());
        if (member == null)
            return;

        member.getSettings().getSetting(event.getSetting()).setValue(event.getValue());
    }
}
