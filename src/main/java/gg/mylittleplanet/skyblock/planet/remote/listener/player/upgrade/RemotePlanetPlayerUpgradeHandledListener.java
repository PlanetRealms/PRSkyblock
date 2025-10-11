package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeHandledEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runInitiatorActionsAfterUpgrade;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterUpgrade;

@MLPRemoteListener(RemotePlanetPlayerUpgradeHandledEvent.class)
public class RemotePlanetPlayerUpgradeHandledListener implements EventSubscriber<RemotePlanetPlayerUpgradeHandledEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerUpgradeHandledEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final PlanetUpgrade upgrade = event.getUpgrade();
        System.out.println("UPGRADE HANDLED EVENT TARGET = " + event.getRemoteServer() + " | CURRENT = " + INSTANCE.getServerId());

        if (!event.isUpgradeSuccessful()) {
            ErrorLog.unexpectedError(
                    playerId,
                    "Unexpectedly failed to execute upgrade " + upgrade + " planet on a remote server"
            );
            return;
        }

        final RemotePlanetData remotePlanetData = event.getRemoteServer().equals(INSTANCE.getServerId())
                ? RemotePlanetData.of(planetDataManager.getFromCache(planetId))
                : remotePlanetManager.getPlanetDataByPlanetId(event.getRemoteServer(), planetId);

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer != null) {
            final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

            runInitiatorActionsAfterUpgrade(mlpPlayer, remotePlanetData, upgrade);
        }

        runMemberActionsAfterUpgrade(playerId, remotePlanetData, upgrade);
    }
}