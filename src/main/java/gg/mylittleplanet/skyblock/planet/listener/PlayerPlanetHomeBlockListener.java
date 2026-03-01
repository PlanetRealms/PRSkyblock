package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetHomeBlockListener implements Listener {
    private final MLPSounds sounds = INSTANCE.getSounds();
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
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_HOME_PLACE_BLOCK.get()));
            sounds.get("planet-home-place-block").play(player);
            return;
        }

        // Protect ground below: single block at feet Y-1
        final double groundY = homeFeetY - 1.0;
        if (blockLoc.getX() == homeBlockLoc.getX() &&
                blockLoc.getY() == groundY &&
                blockLoc.getZ() == homeBlockLoc.getZ()) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_HOME_PLACE_BLOCK.get()));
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
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_HOME_BREAK_BLOCK.get()));
            sounds.get("planet-home-break-block").play(player);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    // FIXME enter event is not triggered when /planet go is ran while already on the planet. Should it be ran or should there be a different event?
    private void onPlanetJoinEvent(PlayerPlanetEnterEvent event) {
        System.out.println("ENTER EVENT TRIGGERED");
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
        if (!groundBlock.isEmpty() && !groundBlock.isLiquid()) {
            System.out.println("IS OKAY??");
            return;
        }
        
        final var originalMaterial = groundBlock.getType();
        groundBlock.setType(Material.BEDROCK);
        System.out.println("SET TO BEDROCK");

        taskScheduler.schedule(Tasks.timer(INSTANCE, 20, 20, ctx -> {
            if (!player.isOnline() || player.getLocation().distanceSquared(groundLoc) > 2) {
                groundBlock.setType(originalMaterial);
                ctx.cancel();
            }
        }));
    }
}
