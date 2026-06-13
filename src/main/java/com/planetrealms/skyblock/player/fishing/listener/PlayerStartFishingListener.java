package com.planetrealms.skyblock.player.fishing.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrades;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import com.planetrealms.skyblock.player.fishing.task.FishingSurfaceDetectionTask;
import com.planetrealms.toolkit.task.TaskScheduler;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerStartFishingListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerStartFishing(PlayerThrowFishingHookEvent event) {
        final PRPlayer PRPlayer = event.getPlayer();
        final Player player = PRPlayer.getOnlinePlayer();
        if (player == null) return;
        final UUID playerId = player.getUniqueId();

        final String worldName = player.getWorld().getName();
        if (planetWorldManager.isPlanetWorld(worldName) && !planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;

        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (remotePlanetData == null) return;

        final PlanetUpgrades upgrades = remotePlanetData.getUpgrades();

        final FishHook fishHook = event.getBukkitEvent().getHook();

        final var attribute = PRPlayer.getAttributes().getFishTimeMultiplier().getValue();
        final double fishingSpeedBonus = attribute.getFinalAmount();
        final int minWait = (int) (upgrades.getFishingMinWaitTicks() / fishingSpeedBonus);
        final int maxWait = (int) (upgrades.getFishingMaxWaitTicks() / fishingSpeedBonus);

        fishHook.setWaitTime(minWait, maxWait);

        taskScheduler.schedule(new FishingSurfaceDetectionTask(INSTANCE, event));
    }
}
