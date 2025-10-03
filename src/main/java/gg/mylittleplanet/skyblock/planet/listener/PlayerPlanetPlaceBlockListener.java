package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetPlayerOwnableBlocksConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetPlaceBlockListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlaceBlock(BlockPlaceEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        if (!playerManager.getPlanetIdForPlayer(playerId).equals(planet.getPlanetId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_YOUR_PLANET.get()));
            INSTANCE.getSounds().get("planet-not-your-planet").play(player);
            event.setCancelled(true);
            return;
        }

        final Block block = event.getBlockPlaced();

        if (!planet.getRegionBox().contains(block.getX(), block.getY(), block.getZ())) {
            event.setCancelled(true);
            return;
        }

        final PlanetData planetData = planet.getPlanetData();
        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planetData,
                PlanetMemberSettingImpl.PLACE_BLOCKS
        )) {
            event.setCancelled(true);
            return;
        }

        final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

        if (!new PlayerPlanetBlockPlaceEvent(planet, mlpPlayer, block, event.getBlockAgainst()).callEvent()) {
            event.setCancelled(true);
            return;
        }

        if (PlanetPlayerOwnableBlocksConfig.BLOCK_LIST.get().contains(block.getType().name()))
            planet.addPlayerOwnedBlock(block);
    }
}
