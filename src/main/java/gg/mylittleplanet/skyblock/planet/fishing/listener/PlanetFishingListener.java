package gg.mylittleplanet.skyblock.planet.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.fishing.event.PlayerPlanetStartFishingEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.World;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetFishingListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    // FIXME run custom events??
    @EventHandler(ignoreCancelled = true)
    private void onPlanetBlockBreak(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.FISHING) return;

        final Player player = event.getPlayer();
        final World world = player.getWorld();

        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), world.getName())) return;

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(world.getName());
        if (planetInstance == null) return;

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        // FIXME on the event add points to fishing skill
        if (!new PlayerPlanetStartFishingEvent(planetInstance, mlpPlayer).callEvent()) {
            event.setCancelled(true);
            return;
        }

        // FIXME maybe move this to the custom event listener?
        final PlanetUpgrades upgrades = planetInstance.getPlanetData().getUpgrades();

        final FishHook fishHook = event.getHook();
        fishHook.setWaitTime(upgrades.getFishingMinWaitTicks(), upgrades.getFishingMaxWaitTicks());
    }
}
