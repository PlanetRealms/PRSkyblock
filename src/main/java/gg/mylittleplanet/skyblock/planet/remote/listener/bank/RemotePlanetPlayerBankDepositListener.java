package gg.mylittleplanet.skyblock.planet.remote.listener.bank;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.bank.RemotePlanetPlayerBankDepositEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutPlanetBankDeposit;

@MLPRemoteListener(eventType = RemotePlanetPlayerBankDepositEvent.class)
public class RemotePlanetPlayerBankDepositListener implements EventSubscriber<RemotePlanetPlayerBankDepositEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerBankDepositEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();

        System.out.println("REMOTE PLANET PLAYER BANK DEPOSIT: " + event.getPlanetId() + " | " + playerId + " | " + amount);

        // if the event it is not meant for this server, we just notify the members of the remote planet
        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
            notifyMembersAboutPlanetBankDeposit(
                    planetId,
                    planetData.getMemberUUIDs(true),
                    playerId,
                    amount,
                    planetData.getPlanetBankBalance()
            );

            System.out.println("JUST NOTIFYING MEMBERS ABOUT REMOTE PLANET BANK DEPOSIT: " + planetId + " | " + playerId + " | " + amount);
            return;
        }


        System.out.println("HANDLING REMOTE PLANET PLAYER BANK DEPOSIT: " + planetId + " | " + playerId + " | " + amount);
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.depositToPlanetBank(amount);

        notifyMembersAboutPlanetBankDeposit(
                planetId,
                planetData.getMembersUUIDs(true),
                playerId,
                amount,
                planetData.getPlanetBankBalance()
        );
    }
}