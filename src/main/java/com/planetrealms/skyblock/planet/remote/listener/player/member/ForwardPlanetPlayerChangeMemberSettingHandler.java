package com.planetrealms.skyblock.planet.remote.listener.player.member;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.remote.event.player.member.ForwardPlanetPlayerChangeMemberSettingEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetPlayerChangeMemberSettingEvent.class)
public class ForwardPlanetPlayerChangeMemberSettingHandler
        implements RequestHandler<ForwardPlanetPlayerChangeMemberSettingEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetPlayerChangeMemberSettingEvent request) {
        try {
            return CompletableFuture.completedFuture(this.execute(request));
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    private boolean execute(@NotNull ForwardPlanetPlayerChangeMemberSettingEvent event) {
        final PlanetData planetData = planetDataManager.getFromCache(event.getPlanetId());
        if (planetData == null)
            return false;

        final PlanetMember member = planetData.getMembers().get(event.getMemberId());
        if (member == null)
            return false;

        member.getSettings().getSetting(event.getSetting()).setValue(event.getValue());
        return true;
    }
}
