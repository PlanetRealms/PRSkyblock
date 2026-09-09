
package com.planetrealms.skyblock.player.home.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.skyblock.player.home.cmd.arg.PlayerHomeArgument;
import com.planetrealms.skyblock.player.home.gui.PlayerHomesGUI;
import com.planetrealms.skyblock.player.tp.PlayerTeleportCountdownTask;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Task;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class HomeCommand extends PaperUsageCommandTree {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public HomeCommand() {
        super("home");

        this.then(new PlayerHomeArgument()
                .setOptional(true)
                .executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();
                    final Optional<PlayerHome> optionalHome = args.getOptionalUnchecked(0);

                    final PRPlayer player = playerManager.getFromCache(playerId);
                    final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-player-home"))
                        return;

                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-player-home", 250))
                        return;

                    if (optionalHome.isEmpty()) {
                        if (player.getHomes().isEmpty()) {
                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_NO_HOMES.get()
                            ));
                            sounds.get("player-no-homes").play(sender);
                            return;
                        }
                        new PlayerHomesGUI(player, sender).show(sender);
                        sounds.get("player-homes-gui-open").play(sender);
                        return;
                    }

                    final PlayerHome home = optionalHome.get();
                    final PRPlayer prPlayer = playerManager.getFromCache(playerId);

                    planetManager.runActionLocalOrRemoteSync(
                            "home_cmd",
                            sender,
                            planetId,
                            planetInstance -> this.runWithCountdown(sender, () -> {
                                planetInstance.joinPlayer(sender, LocationDataParser.toBukkitLocation(home.getLocationData()));
                                this.playTeleportStuff(sender, home);
                            }),
                            (server, remotePlanetData) -> this.runWithCountdown(sender, () -> {
                                this.playTeleportStuff(sender, home);
                                taskScheduler.schedule(Tasks.later(INSTANCE, 20L, ctx ->
                                        remotePlanetManager.joinRemotePlanet(prPlayer, server, planetId, home.getLocationData())
                                ));
                            }),
                            () -> cooldownManager.addActionCooldown(sender, "planet-not-created-player-home", 3000),
                            true
                    );
                })
        );
    }

    private void runWithCountdown(@NotNull Player player, @NotNull Runnable action) {
        teleportManager.teleportWithCountdown(player, new PlayerTeleportCountdownTask(
                INSTANCE,
                Set.of(player),
                4,
                new int[]{4, 3, 2},
                secs -> {
                    sounds.get("player-home-tp-countdown").play(player);
                    return ColorUtils.color(
                            PRMessages.PLAYER_HOME_TP_COUNTDOWN.get(),
                            Placeholder.unparsed("time", String.valueOf(secs - 1))
                    );
                },
                completionReason -> {
                    if (completionReason == Task.CompletionReason.CANCELLED) {
                        sounds.get("player-home-tp-countdown-cancelled").play(player);
                        player.sendMessage(ColorUtils.color(
                                PRMessages.PLAYER_HOME_TP_COUNTDOWN_CANCELLED.get()
                        ));
                        return;
                    }

                    action.run();
                }
        ));
    }

    private void playTeleportStuff(Player sender, PlayerHome home) {
        sounds.get("player-home-teleport").play(sender);
        sender.sendMessage(ColorUtils.color(
                PRMessages.PLAYER_HOME_TELEPORT.get(),
                Placeholder.parsed("home_name", home.getName()),
                Placeholder.parsed("x", String.valueOf(home.getLocationData().x())),
                Placeholder.parsed("y", String.valueOf(home.getLocationData().y())),
                Placeholder.parsed("z", String.valueOf(home.getLocationData().z()))
        ));
    }
}
