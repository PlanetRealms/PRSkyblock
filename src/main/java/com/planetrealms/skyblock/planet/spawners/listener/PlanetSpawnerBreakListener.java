package com.planetrealms.skyblock.planet.spawners.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.spawners.PlanetSpawner;
import com.planetrealms.skyblock.planet.spawners.PlanetSpawnerInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Optional;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetSpawnerBreakListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();

        final PlanetInstance instance = event.getPlanetInstance();

        final Optional<PlanetSpawnerInstance> optional = instance.getActiveSpawners()
                .stream()
                .filter(planetSpawner -> planetSpawner.getLocation().getBlock().equals(block))
                .findFirst();

        if (optional.isEmpty()) return;

        final Player player = event.getPlayer().getOnlinePlayer();
        if (player == null) return;

        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                instance.getPlanetData(),
                PlanetMemberSettingImpl.PLACE_AND_BREAK_SPAWNERS
        )) {
            event.setCancelled(true);
            return;
        }

        final PlanetSpawnerInstance planetSpawnerInstance = optional.get();
        final PlanetSpawner planetSpawner = planetSpawnerInstance.getPlanetSpawner();

        if (planetSpawner.getStack() == 1) {
            planetSpawnerInstance.remove();
            // FIXME SAME ISSUE AS AE?
            event.setDropItems(false);
        } else {
            event.setCancelled(true);
            planetSpawner.setStack(planetSpawner.getStack() - 1);
        }

        block.getWorld().dropItemNaturally(
                block.getLocation(),
                planetSpawnerInstance.getPlanetSpawnerType().toItemStack()
        );

        player.sendMessage(ColorUtils.color(PRMessages.PLANET_SPAWNER_BROKEN.get()));
        INSTANCE.getSounds().get("planet-spawner-broken").play(player);
    }
}
