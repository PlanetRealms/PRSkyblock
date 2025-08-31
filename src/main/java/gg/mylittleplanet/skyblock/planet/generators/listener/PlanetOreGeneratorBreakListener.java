package gg.mylittleplanet.skyblock.planet.generators.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.planet.generators.PlanetOreGenerator;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@MLPListener
public class PlanetOreGeneratorBreakListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();
        final PlanetData data = event.getPlanetInstance().getPlanetData();

        final Set<PlanetOreGenerator> generators = new HashSet<>(data.getOreGenerators());
        final Optional<PlanetOreGenerator> optional = generators.stream()
                .filter(planetOreGenerator -> planetOreGenerator.getLocationData().toBukkitLocation().getBlock().equals(block))
                .findFirst();
        if (optional.isEmpty()) return;

        final Player player = event.getPlayer().getOnlinePlayer();
        if (player == null) return;

        final PlanetOreGenerator planetOreGenerator = optional.get();
        if (player.isSneaking()) {
            data.getOreGenerators().remove(planetOreGenerator);

            event.setDropItems(false);
            block.getWorld().dropItemNaturally(block.getLocation(), planetOreGenerator.getOreGeneratorType().toItemStack());
            player.sendMessage(ColorUtils.color(MLPMessages.ORE_GENERATOR_BROKEN.getValue()));
            MLPSkyblock.INSTANCE.getSounds().get("planet-generator-broken").play(player);
            return;
        }

        event.setCancelled(true);
        planetOreGenerator.breakBlock();
    }
}
