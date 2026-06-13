package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetOpenChestListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onChestOpen(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock().getType() != Material.CHEST)
            return;

        final Player player = event.getPlayer();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        final PlanetData planetData = planet.getPlanetData();
        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planetData,
                PlanetMemberSettingImpl.OPEN_CHEST
        )) {
            event.setCancelled(true);
            return;
        }
    }
}
