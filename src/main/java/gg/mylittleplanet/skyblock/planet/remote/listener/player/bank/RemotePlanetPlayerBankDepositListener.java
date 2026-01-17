package gg.mylittleplanet.skyblock.planet.remote.listener.player.bank;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.bank.RemotePlanetPlayerBankDepositEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankDepositCmdExecutor.notifyMembersAboutPlanetBankDeposit;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerBankDepositEvent.class)
public class RemotePlanetPlayerBankDepositListener implements PlanetEventSubscriber<RemotePlanetPlayerBankDepositEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerBankDepositEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();
        final String targetServer = event.getRemoteServer();

        // if the event it is not meant for this server, we just notify the members of the remote planet
        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            notifyMembersAboutPlanetBankDeposit(
                    planetId,
                    planetData.getMembersUUIDs(true),
                    playerId,
                    amount,
                    planetData.getBankBalance()
            );

            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.depositToBank(amount);

        notifyMembersAboutPlanetBankDeposit(
                planetId,
                planetData.getMembersUUIDs(true),
                playerId,
                amount,
                planetData.getBankBalance()
        );
    }
}