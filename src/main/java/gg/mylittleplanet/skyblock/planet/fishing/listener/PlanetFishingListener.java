package gg.mylittleplanet.skyblock.planet.fishing.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import org.bukkit.World;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

@MLPListener
public class PlanetFishingListener implements Listener {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    // FIXME run custom events??
    @EventHandler(ignoreCancelled = true)
    private void onPlanetBlockBreak(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.FISHING) return;

        final Player player = event.getPlayer();
        final World world = player.getWorld();

        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), world.getName())) return;

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(world.getName());
        if (planetInstance == null) return;

        final PlanetUpgrades upgrades = planetInstance.getPlanetData().getUpgrades();

        final FishHook fishHook = event.getHook();
        fishHook.setWaitTime(upgrades.getFishingMinWaitTicks(), upgrades.getFishingMaxWaitTicks());
    }
}
