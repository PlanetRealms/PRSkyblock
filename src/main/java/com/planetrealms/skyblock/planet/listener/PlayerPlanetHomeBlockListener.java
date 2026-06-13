package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.LocationDataParser;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetHomeBlockListener implements Listener {
    private final PRSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerPlanetHomeBlock(PlayerPlanetBlockPlaceEvent event) {
        final var player = event.getPlayer().getOnlinePlayer();
        final var block = event.getBlock();
        final var planet = event.getPlanetInstance();

        final var planetHome = planet.getPlanetData().getPlanetHomeLocation();
        if (planetHome == null) return;

        // Snap locations to block coordinates (floor X,Y,Z)
        final Location homeBlockLoc = LocationDataParser.toBukkitLocation(planetHome);
        homeBlockLoc.setX(Math.floor(homeBlockLoc.getX()));
        homeBlockLoc.setY(Math.floor(homeBlockLoc.getY()));
        homeBlockLoc.setZ(Math.floor(homeBlockLoc.getZ()));

        final Location blockLoc = block.getLocation();

        // Protect standing area: 2 blocks high (feet Y to head Y+1)
        final double homeFeetY = homeBlockLoc.getY();
        final double homeHeadY = homeFeetY + 1.0;
        if (blockLoc.getX() == homeBlockLoc.getX() &&
                (blockLoc.getY() == homeFeetY || blockLoc.getY() == homeHeadY) &&
                blockLoc.getZ() == homeBlockLoc.getZ()) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_HOME_PLACE_BLOCK.get()));
            sounds.get("planet-home-place-block").play(player);
            return;
        }

        // Protect ground below: single block at feet Y-1
        final double groundY = homeFeetY - 1.0;
        if (blockLoc.getX() == homeBlockLoc.getX() &&
                blockLoc.getY() == groundY &&
                blockLoc.getZ() == homeBlockLoc.getZ()) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_HOME_PLACE_BLOCK.get()));
            sounds.get("planet-home-place-block").play(player);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerPlanetHomeBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final var player = event.getPlayer().getOnlinePlayer();
        final var block = event.getBlock();
        final var planet = event.getPlanetInstance();

        final var planetHome = planet.getPlanetData().getPlanetHomeLocation();
        if (planetHome == null) return;

        // Snap locations to block coordinates (floor X,Y,Z)
        final Location homeBlockLoc = LocationDataParser.toBukkitLocation(planetHome);
        homeBlockLoc.setX(Math.floor(homeBlockLoc.getX()));
        homeBlockLoc.setY(Math.floor(homeBlockLoc.getY()));
        homeBlockLoc.setZ(Math.floor(homeBlockLoc.getZ()));

        final Location blockLoc = block.getLocation();

        // Make ground below unbreakable: single block at feet Y-1
        final double homeFeetY = homeBlockLoc.getY();
        final double groundY = homeFeetY - 1.0;
        if (blockLoc.getX() == homeBlockLoc.getX() &&
                blockLoc.getY() == groundY &&
                blockLoc.getZ() == homeBlockLoc.getZ()) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_HOME_BREAK_BLOCK.get()));
            sounds.get("planet-home-break-block").play(player);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlanetJoinEvent(PlayerPlanetEnterEvent event) {
        final var player = event.getPlayer().getOnlinePlayer();
        final var planet = event.getPlanetInstance();

        final var planetHome = planet.getPlanetData().getPlanetHomeLocation();
        if (planetHome == null) return;

        // Snap to block coordinates
        final Location homeBlockLoc = LocationDataParser.toBukkitLocation(planetHome);
        homeBlockLoc.setX(Math.floor(homeBlockLoc.getX()));
        homeBlockLoc.setY(Math.floor(homeBlockLoc.getY()));
        homeBlockLoc.setZ(Math.floor(homeBlockLoc.getZ()));

        final double homeFeetY = homeBlockLoc.getY();
        final double groundY = homeFeetY - 1.0;
        final Location groundLoc = homeBlockLoc.clone();
        groundLoc.setY(groundY);

        final var groundBlock = groundLoc.getBlock();
        if (!groundBlock.isEmpty() && !groundBlock.isLiquid()) 
            return;
        
        final var originalMaterial = groundBlock.getType();
        groundBlock.setType(Material.BEDROCK);

        final Runnable runnable = () -> groundBlock.setType(originalMaterial);
        planet.getShutdownFallbackActions().add(runnable);

        taskScheduler.schedule(Tasks.timer(INSTANCE, 20, 20, ctx -> {
            if (!planet.getShutdownFallbackActions().contains(runnable)) {
                ctx.cancel();
                return;
            }

            if (!player.isOnline() || player.getLocation().distanceSquared(groundLoc) > 2) {
                groundBlock.setType(originalMaterial);
                planet.getShutdownFallbackActions().remove(runnable);
                ctx.cancel();
            }
        }));
    }
}
