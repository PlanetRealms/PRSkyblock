package com.planetrealms.skyblock.planet.remote.listener.player.member;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangeMemberSettingRequest;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetPlayerChangeMemberSettingRequest.class)
public class PlanetPlayerChangeMemberSettingRequestHandler
        implements RequestHandler<PlanetPlayerChangeMemberSettingRequest, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(PlanetPlayerChangeMemberSettingRequest request) {
        return ForwardRequestExecution.onMainThread(() -> this.execute(request));
    }

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    private boolean execute(@NotNull PlanetPlayerChangeMemberSettingRequest event) {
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
