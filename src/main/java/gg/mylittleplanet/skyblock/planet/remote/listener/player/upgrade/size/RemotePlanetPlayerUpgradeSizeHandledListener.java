package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade.size;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.RemotePlanetActionContext;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.size.RemotePlanetPlayerUpgradeSizeHandledEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlanetPlayerUpgradeSizeHandledEvent.class)
public class RemotePlanetPlayerUpgradeSizeHandledListener implements EventSubscriber<RemotePlanetPlayerUpgradeSizeHandledEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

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
            final MLPPlayer mlpPlayer = playerManager.get(playerId);

            runInitiatorActionsAfterUpgradeSize(mlpPlayer, remotePlanetData);
        }

        runMemberActionsAfterUpgradeSize(playerId, remotePlanetData);
    }

    public static void runInitiatorActionsAfterUpgradeSize(@NotNull MLPPlayer player, @NotNull RemotePlanetData planetData) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
        final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        actionManager.runAction(
                new RemotePlanetActionContext(player, planetData),
                upgrade.actionsForInitiator(),
                new HashMap<>()
        );
    }

    public static void runMemberActionsAfterUpgradeSize(@NotNull UUID playerId, @NotNull RemotePlanetData planetData) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
        final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        // the actions for the initiator will be run separately
        planetData.getMemberUUIDs(true).stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .filter(member -> !member.getUniqueId().equals(playerId)) // don't run actions for the initiator
                .forEach(member -> {
                    final MLPPlayer mlpMember = INSTANCE.getPlayerManager().get(member.getUniqueId());
                    actionManager.runAction(
                            new RemotePlanetActionContext(mlpMember, planetData),
                            upgrade.actionsForMembers(),
                            new HashMap<>()
                    );
                });
    }
}