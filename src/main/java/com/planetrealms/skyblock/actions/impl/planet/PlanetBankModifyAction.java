package com.planetrealms.skyblock.actions.impl.planet;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.RemotePlanetActionContext;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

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
                    DEBUG_LOGGER.error(
                            List.of(DebugSourceImpl.PLANET_BANK, DebugSourceImpl.CUSTOM_ACTION),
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
