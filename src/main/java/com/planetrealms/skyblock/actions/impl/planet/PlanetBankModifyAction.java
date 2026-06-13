package com.planetrealms.skyblock.actions.impl.planet;

import com.planetrealms.protocol.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.RemotePlanetActionContext;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.utils.ErrorLog;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetBankModifyAction extends CustomAction<RemotePlanetActionContext> {

    @Override
    public boolean runAction(@NotNull RemotePlanetActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final RemotePlanetData remotePlanetData = contextType.getRemotePlanetData();

        final long amount = Long.parseLong(args[0]);
        final PlanetManager planetManager = PRSkyblock.INSTANCE.getPlanetManager();
        planetManager.modifyPlanetBankBalanceAsync(remotePlanetData.getPlanetId(), amount)
                .exceptionally(ex -> {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_BANK,
                            "modifying planet bank balance for planet " + remotePlanetData.getPlanetId(),
                            ex
                    );
                    return null;
                });
        return true;
    }

    @Override
    public @NotNull Class<RemotePlanetActionContext> getContextClass() {
        return RemotePlanetActionContext.class;
    }
}
