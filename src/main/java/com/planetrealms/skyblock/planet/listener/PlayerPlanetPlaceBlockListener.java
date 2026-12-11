package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.utils.BlockUtils;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetPlaceBlockListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlaceBlock(BlockPlaceEvent event) {
        final Player player = event.getPlayer();
        final Block block = event.getBlockPlaced();
        final Block blockAgainst = event.getBlockAgainst();
        this.handleBlockPlace(player, block, blockAgainst, block.getType(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBucketEmpty(PlayerBucketEmptyEvent event) {
        final Player player = event.getPlayer();
        final Block block = event.getBlockClicked().getRelative(event.getBlockFace());
        final Block blockAgainst = event.getBlockClicked();
        this.handleBlockPlace(player, block, blockAgainst, BlockUtils.resolveBucketMaterial(event.getBucket()), event);
    }

    private void handleBlockPlace(Player player, Block block, Block blockAgainst, Material placedMaterial, Cancellable event) {
        final UUID playerId = player.getUniqueId();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        if (!this.passBlockPlace(player, block)) {
            event.setCancelled(true);
            return;
        }

        final PRPlayer prPlayer = playerManager.getFromCache(playerId);

        if (!new PlayerPlanetBlockPlaceEvent(planet, prPlayer, block, blockAgainst, placedMaterial).callEvent()) {
            event.setCancelled(true);
            return;
        }

        System.out.println("ADD PLAYER OWNED BLOCK: " + block.getType() + " at " + block.getLocation());
        planet.addPlayerOwnedBlock(block);
    }

    private boolean passBlockPlace(Player player, Block block) {
        final UUID playerId = player.getUniqueId();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return false;

        if (!playerManager.getPlanetIdForPlayer(playerId).equals(planet.getPlanetId())) {
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_YOUR_PLANET.get()));
            INSTANCE.getSounds().get("planet-not-your-planet").play(player);
            return false;
        }

        if (!planet.contains(block)) return false;

        final PlanetData planetData = planet.getPlanetData();
        return PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planetData,
                PlanetMemberSettingImpl.PLACE_BLOCKS
        );
    }
}
