package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingSurfaceDetectionTask;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerStartFishingListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerStartFishing(PlayerThrowFishingHookEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;
        final UUID playerId = player.getUniqueId();

        final String worldName = player.getWorld().getName();
        if (planetWorldManager.isPlanetWorld(worldName) && !planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;

        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (remotePlanetData == null) return;

        final PlanetUpgrades upgrades = remotePlanetData.getUpgrades();

        final FishHook fishHook = event.getBukkitEvent().getHook();

        final var attribute = mlpPlayer.getAttributes().getFishTimeMultiplier().getValue();
        final double fishingSpeedBonus = attribute.getFinalAmount();
        final int minWait = (int) (upgrades.getFishingMinWaitTicks() / fishingSpeedBonus);
        final int maxWait = (int) (upgrades.getFishingMaxWaitTicks() / fishingSpeedBonus);

        fishHook.setWaitTime(minWait, maxWait);

        taskScheduler.schedule(new FishingSurfaceDetectionTask(INSTANCE, event));
    }
}
