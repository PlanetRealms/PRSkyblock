package gg.mylittleplanet.skyblock.player.home.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.home.cmd.arg.PlayerHomeArgument;
import gg.mylittleplanet.skyblock.player.home.gui.PlayerHomesGUI;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class HomeCommand extends UsageCommandTree {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public HomeCommand() {
        super("home");

        this.then(new PlayerHomeArgument()
                .setOptional(true)
                .executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();
                    final Optional<PlayerHome> optionalHome = args.getOptionalUnchecked(0);

                    final MLPPlayer player = playerManager.getFromCache(playerId);
                    final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-player-home"))
                        return;

                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-player-home", 250))
                        return;

                    if (optionalHome.isEmpty()) {
                        if (player.getHomes().isEmpty()) {
                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_NO_HOMES.get()
                            ));
                            sounds.get("player-no-homes").play(sender);
                            return;
                        }
                        new PlayerHomesGUI(player, sender).show(sender);
                        sounds.get("player-homes-gui-open").play(sender);
                        return;
                    }

                    final PlayerHome home = optionalHome.get();

                    final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                    if (targetServer != null) {
                        this.playTeleportStuff(sender, home);
                        taskScheduler.schedule(Tasks.later(INSTANCE, 20L, ctx ->
                                remotePlanetManager.joinRemotePlanet(sender, targetServer, planetId, home.getLocationData())
                        ));
                        return;
                    }

                    planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                        if (planet == null) {
                            cooldownManager.addActionCooldown(sender, "planet-not-created-player-home", 3000);
                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                            sounds.get("planet-not-created").play(sender);
                            return;
                        }

                        planet.joinPlayer(sender, home.getLocationData().toBukkitLocation());
                        this.playTeleportStuff(sender, home);
                    }).exceptionally(throwable -> {
                        ErrorLog.unexpectedError(sender, "Failed to join home planet from player home", throwable);
                        return null;
                    });
                })
        );
    }


    private void playTeleportStuff(Player sender, PlayerHome home) {
        sounds.get("player-home-teleport").play(sender);
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_HOME_TELEPORT.get(),
                Placeholder.parsed("home_name", home.getName()),
                Placeholder.parsed("x", String.valueOf(home.getLocationData().x())),
                Placeholder.parsed("y", String.valueOf(home.getLocationData().y())),
                Placeholder.parsed("z", String.valueOf(home.getLocationData().z()))
        ));
    }
}
