package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.LocationArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.cmd.NavigationCommandAccess;
import com.planetrealms.skyblock.cmd.config.NavigationCommandConfig;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.tp.PlayerTeleportCountdownTask;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Task;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class SpawnCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public SpawnCommand() {
        super("spawn");

        this.executesPlayer((sender, args) -> {
                    if (!NavigationCommandAccess.check(sender, NavigationCommandConfig.SPAWN_PERMISSION.get(),
                            NavigationCommandConfig.SPAWN_SERVER_TYPES.get())) return;

                    teleportManager.teleportWithCountdown(sender, new PlayerTeleportCountdownTask(
                            INSTANCE,
                            Set.of(sender),
                            4,
                            new int[]{4, 3, 2},
                            secs -> {
                                sounds.get("player-spawn-tp-countdown").play(sender);
                                return ColorUtils.color(
                                        PRMessages.PLAYER_SPAWN_TP_COUNTDOWN.get(),
                                        Placeholder.unparsed("time", String.valueOf(secs - 1))
                                );
                            },
                            completionReason -> {
                                if (completionReason == Task.CompletionReason.CANCELLED) {
                                    sounds.get("player-spawn-tp-countdown-cancelled").play(sender);
                                    sender.sendMessage(ColorUtils.color(
                                            PRMessages.PLAYER_SPAWN_TP_COUNTDOWN_CANCELLED.get()
                                    ));
                                    return;
                                }

                                sounds.get("player-spawn-tp").play(sender);
                                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_SPAWN_TP.get()));
                                teleportManager.teleportToServerSpawn(sender, ProtocolServerType.LOBBY);
                            }
                    ));
                })
                .thenNestedWithUsage(
                        new LiteralArgument("set")
                                .withPermission("pr.admin.command.spawn.set"),
                        new LocationArgument("location")
                                .setOptional(true)
                                .executes((sender, args) -> {
                                    final Optional<Location> argLoc = args.getOptionalUnchecked(0);
                                    Location loc;
                                    if (argLoc.isPresent())
                                        loc = argLoc.get();
                                    else {
                                        if (sender instanceof Player player)
                                            loc = player.getLocation();
                                        else {
                                            sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_COMMAND_ONLY.get()));
                                            return;
                                        }
                                    }

                                    WorldManagerConfig.SPAWN_LOCATION.set(loc);
                                    sender.sendMessage(ColorUtils.color(PRMessages.SPAWN_SET.get()));
                                })
                );
    }
}
