package com.planetrealms.skyblock.actions.impl.planet;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.RemotePlanetActionContext;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@NotNullByDefault
public class PlanetBankModifyAction extends CustomAction<RemotePlanetActionContext> {

    public PlanetBankModifyAction() {
        super(RemotePlanetActionContext.class, true);
    }

    @Override
    public CompletableFuture<Boolean> runAction(RemotePlanetActionContext contextType,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders) {
        final RemotePlanetData remotePlanetData = contextType.getRemotePlanetData();

        final long amount = Long.parseLong(args[0]);
        final PlanetManager planetManager = PRSkyblock.INSTANCE.getPlanetManager();
        return planetManager.modifyPlanetBankBalanceAsync(remotePlanetData.getPlanetId(), amount)
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            List.of(DebugSourceImpl.PLANET_BANK, DebugSourceImpl.CUSTOM_ACTION),
                            "modifying planet bank balance for planet " + remotePlanetData.getPlanetId(),
                            ex
                    );
                    return null;
                })
                .thenApply(Objects::nonNull);
    }
}
