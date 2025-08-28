package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade.size;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.size.RemotePlanetPlayerUpgradeSizeHandledEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runInitiatorActionsAfterUpgradeSize;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterUpgradeSize;

@MLPRemoteListener(eventType = RemotePlanetPlayerUpgradeSizeHandledEvent.class)
public class RemotePlanetPlayerUpgradeSizeHandledListener implements EventSubscriber<RemotePlanetPlayerUpgradeSizeHandledEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerUpgradeSizeHandledEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);

        if (!event.isUpgradeSuccessful()) {
            ErrorLog.unexpectedError(playerId, "Unexpectedly failed to upgrade island size on a remote server");
            return;
        }

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer != null) {
            final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

            runInitiatorActionsAfterUpgradeSize(mlpPlayer, remotePlanetData);
        }

        runMemberActionsAfterUpgradeSize(playerId, remotePlanetData);
    }
}