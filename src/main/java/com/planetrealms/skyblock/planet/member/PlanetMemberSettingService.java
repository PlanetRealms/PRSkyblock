package com.planetrealms.skyblock.planet.member;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangeMemberSettingRequest;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.skyblock.server.remote.RequestContext;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.skyblock.setttings.type.SettingValues;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Authoritative member-permission updates; never edit remote snapshots. */
@NotNullByDefault
public final class PlanetMemberSettingService {
    private final PRSkyblock plugin;
    private final BackendRequestExecutor requestExecutor;
    private final PlanetDataManager planetDataManager;
    private final TaskScheduler taskScheduler;

    public PlanetMemberSettingService(PRSkyblock plugin) {
        this.plugin = plugin;
        this.requestExecutor = plugin.getBackendRequestExecutor();
        this.planetDataManager = plugin.getPlanetDataManager();
        this.taskScheduler = plugin.getTaskScheduler();
    }

    public CompletableFuture<Boolean> change(
            String server,
            UUID planetId,
            UUID actorId,
            UUID memberId,
            PlanetMemberSettingImpl setting,
            String valueString
    ) {
        final PlanetPlayerChangeMemberSettingRequest request = new PlanetPlayerChangeMemberSettingRequest(
                planetId,
                actorId,
                memberId,
                setting,
                valueString
        );
        return requestExecutor.execute(
                server,
                request,
                () -> this.applyLocally(request),
                RequestContext.positiveReply(
                        DebugSourceImpl.PLANET_INSTANCE,
                        "change member setting " + setting + " on planet " + planetId
                )
        );
    }

    public CompletableFuture<Boolean> applyLocally(PlanetPlayerChangeMemberSettingRequest request) {
        return taskScheduler.supplySync(plugin, () -> {
            final PlanetData planetData = planetDataManager.getFromCache(request.getPlanetId());
            if (planetData == null)
                return false;

            if (!request.getPlayerId().equals(request.getPlanetId())) {
                final PlanetMember actor = planetData.getMembers().get(request.getPlayerId());
                if (actor == null || !Boolean.TRUE.equals(actor.getSettings()
                        .getSetting(PlanetMemberSettingImpl.MANAGE_PERMISSIONS).getValue()))
                    return false;
            }

            final PlanetMember member = planetData.getMembers().get(request.getMemberId());
            if (member == null)
                return false;

            final var storedSetting = member.getSettings().getSetting(request.getSetting());
            final Object value = SettingValues.parse(
                    storedSetting,
                    request.getValueString()
            );
            member.getSettings().<Object>getSetting(request.getSetting()).setValue(value);
            planetData.postRemoteChange();
            return true;
        });
    }
}
