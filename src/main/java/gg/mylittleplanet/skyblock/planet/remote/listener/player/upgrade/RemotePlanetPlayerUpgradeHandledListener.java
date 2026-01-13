package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeHandledEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.gui.PlanetUpgradeGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runInitiatorActionsAfterUpgrade;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterUpgrade;

@MLPRemoteListener(RemotePlanetPlayerUpgradeHandledEvent.class)
public class RemotePlanetPlayerUpgradeHandledListener implements PlanetEventSubscriber<RemotePlanetPlayerUpgradeHandledEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerUpgradeHandledEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final PlanetUpgrade upgrade = event.getUpgrade();

        if (!event.isUpgradeSuccessful()) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLANET_UPGRADES,
                    playerId,
                    "Unexpectedly failed to execute upgrade " + upgrade + " planet on a remote server"
            );
            return;
        }

        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer != null) {
            final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

            runInitiatorActionsAfterUpgrade(mlpPlayer, remotePlanetData, upgrade);
        }

        runMemberActionsAfterUpgrade(playerId, remotePlanetData, upgrade);

        Bukkit.getOnlinePlayers().stream()
                .map(Player::getOpenInventory)
                .map(InventoryView::getTopInventory)
                .filter(inv -> inv.getHolder() instanceof PlanetUpgradeGUI)
                .map(inv -> (PlanetUpgradeGUI) inv.getHolder())
                .flatMap(gui -> gui.getViewers().stream())
                .forEach(viewer -> {
                    final MLPPlayer viewerMlpPlayer = playerManager.getFromCache(viewer.getUniqueId());
                    // is purposefully showing it again so it will flicker and the player will notice the change
                    new PlanetUpgradeGUI(viewerMlpPlayer, remotePlanetData).show(viewer);
                });
    }
}