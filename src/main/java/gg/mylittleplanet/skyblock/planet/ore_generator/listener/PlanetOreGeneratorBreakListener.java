package gg.mylittleplanet.skyblock.planet.ore_generator.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.planet.ore_generator.PlanetOreGeneratorInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Optional;
import java.util.Set;

@MLPListener
public class PlanetOreGeneratorBreakListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();

        final PlanetInstance instance = event.getPlanetInstance();

        final Optional<PlanetOreGeneratorInstance> optional = Set.copyOf(instance.getActiveOreGenerators())
                .stream()
                .filter(planetOreGenerator -> planetOreGenerator.getLocation().getBlock().equals(block))
                .findFirst();

        if (optional.isEmpty()) return;

        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;

        final PlanetOreGeneratorInstance planetOreGenerator = optional.get();
        if (player.isSneaking()) {
            planetOreGenerator.remove();

            event.setDropItems(false);

            // FIXME I DON'T UNDERSTAND THE DIFFERENCE BETWEEN WHAT IS DROPPED ON SHIFT AND NOT ON SHIFT...
            //    THIS SHOULD'VE BEEN DOCUMENTED...
            block.getWorld().dropItemNaturally(
                    block.getLocation(),
                    planetOreGenerator.getPlanetOreGeneratorType().toItemStack()
            );

            player.sendMessage(ColorUtils.color(MLPMessages.ORE_GENERATOR_BROKEN.get()));
            MLPSkyblock.INSTANCE.getSounds().get("planet-generator-broken").play(player);
            return;
        }

        event.setCancelled(true);
        planetOreGenerator.breakBlock(mlpPlayer);
    }
}
