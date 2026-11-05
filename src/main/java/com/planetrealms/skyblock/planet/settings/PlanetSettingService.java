package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerChangePlanetSettingRequest;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.skyblock.server.remote.RequestContext;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.skyblock.setttings.type.SettingValues;
import com.planetrealms.toolkit.task.TaskScheduler;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Authoritative planet setting changes; the incoming RPC handler delegates here. */
@NotNullByDefault
public final class PlanetSettingService {
    private final PRSkyblock plugin;
    private final BackendRequestExecutor requestExecutor;
    private final PlanetManager planetManager;
    private final TaskScheduler taskScheduler;

    public PlanetSettingService(PRSkyblock plugin) {
        this.plugin = plugin;
        this.requestExecutor = plugin.getBackendRequestExecutor();
        this.planetManager = plugin.getPlanetManager();
        this.taskScheduler = plugin.getTaskScheduler();
    }

    public CompletableFuture<Boolean> change(
            String server,
            UUID planetId,
            UUID actorId,
            PlanetSettingImpl setting,
            String value
    ) {
        final PlanetPlayerChangePlanetSettingRequest request =
                new PlanetPlayerChangePlanetSettingRequest(planetId, actorId, setting, value);
        return requestExecutor.execute(
                server,
                request,
                () -> this.applyLocally(request),
                RequestContext.positiveReply(
                        DebugSourceImpl.PLANET_INSTANCE,
                        "change setting " + setting + " on planet " + planetId
                )
        );
    }

    public CompletableFuture<Boolean> applyLocally(PlanetPlayerChangePlanetSettingRequest request) {
        return taskScheduler.supplySync(plugin, () -> {
            final PlanetInstance planet = planetManager.get(request.getPlanetId());
            if (planet == null)
                return false;

            final PlanetData data = planet.getPlanetData();
            if (!request.getPlayerId().equals(request.getPlanetId())) {
                final PlanetMember member = data.getMembers().get(request.getPlayerId());
                if (member == null || !Boolean.TRUE.equals(member.getSettings()
                        .getSetting(PlanetMemberSettingImpl.PLANET_SETTINGS_MANAGE).getValue()))
                    return false;
            }

            final PlanetSettings settings = data.getSettings();
            final AbstractSetting<?> setting = settings.getSetting(request.getSetting());
            final Object value = SettingValues.parse(setting, request.getValueString());

            if (request.getSetting() == PlanetSettingImpl.PVP
                    && value == PlanetPVPMode.EVERYONE
                    && !data.getVisitors().isEmpty())
                return false;

            settings.setValueAndCallEvent(
                    planet,
                    request.getSetting(),
                    setting,
                    value
            );
            return true;
        });
    }
}
