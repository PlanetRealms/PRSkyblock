package gg.mylittleplanet.skyblock.player.home.cmd;

import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class SetHomeCommand extends PaperUsageCommandTree {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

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
                    final MLPPlayer player = playerManager.getFromCache(playerId);

                    int unlockedSlots = PermissionUtils.getAmount(sender, "mlp.player.homes", 0);
                    if (unlockedSlots <= player.getHomes().size()) {
                        sender.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_HOMES_LIMIT_REACHED.get(),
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
                        sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.get()));
                        sounds.get("not-on-planet").play(sender);
                        return;
                    }

                    if (player.getHome(homeName) != null) {
                        sender.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_HOME_ALREADY_EXISTS.get(),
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
                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_HOME_SET_INVALID_LOC.get()));
                        sounds.get("player-home-set-invalid-loc").play(sender);
                        return;
                    }
                    
                    // Body/head: no liquids (empty/air is OK)
                    for (int yOffset = 0; yOffset <= 2; yOffset++) {  // feet to head
                        final Location checkLoc = loc.clone().add(0, yOffset, 0);
                        if (checkLoc.getBlock().isLiquid()) {
                            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_HOME_SET_INVALID_LOC.get()));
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
                                MLPMessages.PLAYER_HOME_SET.get(),
                                Placeholder.parsed("home_name", homeName),
                                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
                        ));
                        sounds.get("player-home-set").play(sender);
                    }).exceptionally(throwable -> {
                        ErrorLog.unexpectedError(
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
