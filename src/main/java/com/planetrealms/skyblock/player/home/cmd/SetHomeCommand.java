package com.planetrealms.skyblock.player.home.cmd;

import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.NumberUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.skyblock.player.home.gui.PlayerHomesGUI;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.LocationDataParser;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class SetHomeCommand extends PaperUsageCommandTree {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public SetHomeCommand() {
        super("sethome");

        this.then(new StringArgument("name")
                .executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();
                    final String homeName = args.getUnchecked(0);

                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-set-home"))
                        return;

                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-set-player-home", 1500))
                        return;

                    // the player is definitely on this server. It's safe to call this since it should
                    final PRPlayer player = playerManager.getFromCache(playerId);

                    final int unlockedSlots = Math.min(
                            PermissionUtils.getMaxAmount(sender, "pr.player.homes", 0),
                            PlayerHomesGUI.getHomeSlotCount()
                    );
                    if (unlockedSlots <= player.getHomes().size()) {
                        sender.sendMessage(ColorUtils.color(
                                PRMessages.PLAYER_HOMES_LIMIT_REACHED.get(),
                                Placeholder.parsed("limit", String.valueOf(unlockedSlots))
                        ));
                        sounds.get("player-homes-limit-reached").play(sender);
                        return;
                    }

                    final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                    final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                    // if there is the planet loaded on a remote server the player needs to be
                    // there to be able to set the home
                    // he also needs to be in the planet's world
                    if (targetServer != null || !planetManager.isPlanetWorldOfPlayer(playerId, sender.getWorld().getName())) {
                        sender.sendMessage(ColorUtils.color(PRMessages.NOT_ON_PLANET.get()));
                        sounds.get("not-on-planet").play(sender);
                        return;
                    }

                    if (player.getHome(homeName) != null) {
                        sender.sendMessage(ColorUtils.color(
                                PRMessages.PLAYER_HOME_ALREADY_EXISTS.get(),
                                Placeholder.parsed("home_name", homeName)
                        ));
                        sounds.get("player-home-already-exists").play(sender);
                        return;
                    }


                    final Location loc = sender.getLocation().clone();
                    final Location underFeetLoc = loc.clone().subtract(0, 1, 0);
                    
                    // Snap to block grid
                    loc.setY(Math.floor(loc.getY()));
                    underFeetLoc.setY(Math.floor(underFeetLoc.getY()));
                    
                    // Ground must be solid (not empty or liquid)
                    if (underFeetLoc.getBlock().isEmpty() || underFeetLoc.getBlock().isLiquid()) {
                        sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_HOME_SET_INVALID_LOC.get()));
                        sounds.get("player-home-set-invalid-loc").play(sender);
                        return;
                    }
                    
                    // Body/head: no liquids (empty/air is OK)
                    for (int yOffset = 0; yOffset <= 2; yOffset++) {  // feet to head
                        final Location checkLoc = loc.clone().add(0, yOffset, 0);
                        if (checkLoc.getBlock().isLiquid()) {
                            sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_HOME_SET_INVALID_LOC.get()));
                            sounds.get("player-home-set-invalid-loc").play(sender);
                            return;
                        }
                    }


                    planetManager.resolveLocalPlanetInstanceAsync(sender, planetId).thenAccept(planet -> {
                        if (planet == null) {
                            cooldownManager.addActionCooldown(sender, "planet-not-created-set-home", 3000);
                            return;
                        }

                        final Location planetHomeLoc = sender.getLocation().clone();
                        planetHomeLoc.setX(NumberUtils.roundBy(planetHomeLoc.getX(), 1));
                        planetHomeLoc.setY(NumberUtils.roundBy(planetHomeLoc.getY(), 1));
                        planetHomeLoc.setZ(NumberUtils.roundBy(planetHomeLoc.getZ(), 1));

                        final LocationData planetHome = LocationDataParser.fromBukkitLocation(planetHomeLoc);
                        final PlayerHome home = new PlayerHome(
                                homeName,
                                planetHome
                        );

                        player.addHome(home);

                        sender.sendMessage(ColorUtils.color(
                                PRMessages.PLAYER_HOME_SET.get(),
                                Placeholder.parsed("home_name", homeName),
                                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
                        ));
                        sounds.get("player-home-set").play(sender);
                    }).exceptionally(throwable -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_HOMES,
                                sender,
                                "Failed to set home for player " + playerId,
                                throwable
                        );
                        return null;
                    });
                })
        );
    }
}
