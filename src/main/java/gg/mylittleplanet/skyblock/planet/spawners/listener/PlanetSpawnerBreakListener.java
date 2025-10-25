package gg.mylittleplanet.skyblock.planet.spawners.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawner;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawnerInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Optional;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetSpawnerBreakListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();
        if (block.hasMetadata("blockbreakevent-ignore")) return;

        final PlanetInstance instance = event.getPlanetInstance();

        final Optional<PlanetSpawnerInstance> optional = Set.copyOf(instance.getActiveSpawners())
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
            event.setDropItems(false);
        }else{
            event.setCancelled(true);
            planetSpawner.setStack(planetSpawner.getStack() - 1);
        }

        block.getWorld().dropItemNaturally(
                block.getLocation(),
                planetSpawnerInstance.getPlanetSpawnerType().toItemStack()
        );

        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_SPAWNER_BROKEN.get()));
        INSTANCE.getSounds().get("planet-spawner-broken").play(player);
    }
}
