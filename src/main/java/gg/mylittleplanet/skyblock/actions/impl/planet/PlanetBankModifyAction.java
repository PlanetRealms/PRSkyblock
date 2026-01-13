package gg.mylittleplanet.skyblock.actions.impl.planet;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.RemotePlanetActionContext;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetBankModifyAction extends CustomAction<RemotePlanetActionContext> {

    @Override
    public boolean runAction(@NotNull RemotePlanetActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final RemotePlanetData remotePlanetData = contextType.getRemotePlanetData();

        final long amount = Long.parseLong(args[0]);
        final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();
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
