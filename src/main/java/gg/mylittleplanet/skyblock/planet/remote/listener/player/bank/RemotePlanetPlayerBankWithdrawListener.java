package gg.mylittleplanet.skyblock.planet.remote.listener.player.bank;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.bank.RemotePlanetPlayerBankWithdrawEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.bank.PlanetBankWithdrawCmdExecutor.notifyMembersAboutPlanetBankWithdraw;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerBankWithdrawEvent.class)
public class RemotePlanetPlayerBankWithdrawListener implements PlanetEventSubscriber<RemotePlanetPlayerBankWithdrawEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerBankWithdrawEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();
        final String targetServer = event.getRemoteServer();

        // if the event it is not meant for this server, we just notify the members of the remote planet
        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            notifyMembersAboutPlanetBankWithdraw(
                    planetId,
                    planetData.getMembersUUIDs(true),
                    playerId,
                    amount,
                    planetData.getBankBalance()
            );
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.withdrawFromBank(amount);

        notifyMembersAboutPlanetBankWithdraw(
                planetId,
                planetData.getMembersUUIDs(true),
                playerId,
                amount,
                planetData.getBankBalance()
        );
    }
}