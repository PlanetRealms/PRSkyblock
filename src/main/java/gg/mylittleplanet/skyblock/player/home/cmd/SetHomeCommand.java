package gg.mylittleplanet.skyblock.player.home.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.NumberUtils;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class SetHomeCommand extends CommandAPICommand {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public SetHomeCommand() {
        super("sethome");

        this.withArguments(new StringArgument("name"))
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
                                MLPMessages.PLAYER_HOMES_LIMIT_REACHED.getValue(),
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
                    if (targetServer != null || !sender.getWorld().getName().equals(planetId.toString())) {
                        sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.getValue()));
                        sounds.get("not-on-planet").play(sender);
                        return;
                    }

                    if (player.getHome(homeName) != null) {
                        sender.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_HOME_ALREADY_EXISTS.getValue(),
                                Placeholder.parsed("home_name", homeName)
                        ));
                        sounds.get("player-home-already-exists").play(sender);
                        return;
                    }

                    planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                        if (planet == null) {
                            cooldownManager.addActionCooldown(sender, "planet-not-created-set-home", 3000);
                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                            sounds.get("planet-not-created").play(sender);
                            return;
                        }

                        final Location planetHomeLoc = sender.getLocation().clone();
                        planetHomeLoc.setX(NumberUtils.roundBy(planetHomeLoc.getX(), 1));
                        planetHomeLoc.setY(NumberUtils.roundBy(planetHomeLoc.getY(), 1));
                        planetHomeLoc.setZ(NumberUtils.roundBy(planetHomeLoc.getZ(), 1));

                        final LocationData planetHome = LocationData.fromBukkitLocation(planetHomeLoc);
                        final PlayerHome home = new PlayerHome(
                                homeName,
                                planetHome,
                                PlayerHomeConfig.IconPickerGUI.ICONS.getFirst().builder().getMaterial()
                        );

                        player.addHome(home);

                        sender.sendMessage(ColorUtils.color(
                                MLPMessages.PLAYER_HOME_SET.getValue(),
                                Placeholder.parsed("home_name", homeName),
                                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
                        ));
                        sounds.get("player-home-set").play(sender);
                    }).exceptionally(throwable -> {
                        ErrorLog.unexpectedError(sender, "Failed to set home for player " + playerId, throwable);
                        return null;
                    });
                });
    }
}
