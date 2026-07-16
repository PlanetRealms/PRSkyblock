package com.planetrealms.skyblock.planet.ore_generator.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import com.planetrealms.skyblock.planet.ore_generator.PlanetOreGeneratorInstance;
import com.planetrealms.skyblock.player.PRPlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Optional;

@PRListener
public class PlanetOreGeneratorBreakListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();

        final PlanetInstance instance = event.getPlanetInstance();

        final Optional<PlanetOreGeneratorInstance> optional = instance.getActiveOreGenerators()
                .stream()
                .filter(planetOreGenerator -> planetOreGenerator.getLocation().getBlock().equals(block))
                .findFirst();

        if (optional.isEmpty()) return;

        final PRPlayer PRPlayer = event.getPlayer();
        final Player player = PRPlayer.getOnlinePlayer();
        if (player == null) return;

        // If the player is sneaking, then we drop the generator block instance itself.
        // If not, we handle the drops from the ore generator instance.
        final PlanetOreGeneratorInstance planetOreGenerator = optional.get();
        if (player.isSneaking()) {
            planetOreGenerator.remove();

            // FIXME SAME ISSUE AS HERE
            event.setDropItems(false);

            block.getWorld().dropItemNaturally(
                    block.getLocation(),
                    planetOreGenerator.getPlanetOreGeneratorType().toItemStack()
            );

            player.sendMessage(ColorUtils.color(PRMessages.ORE_GENERATOR_BROKEN.get()));
            PRSkyblock.INSTANCE.getSounds().get("planet-generator-broken").play(player);
            return;
        }

        event.setCancelled(true);
        planetOreGenerator.breakBlock(PRPlayer);
    }
}
