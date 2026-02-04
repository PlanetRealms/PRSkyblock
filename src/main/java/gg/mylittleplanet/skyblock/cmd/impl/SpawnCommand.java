package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.LocationArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportCountdownTask;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.Task;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class SpawnCommand extends PaperUsageCommandTree {
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public SpawnCommand() {
        super("spawn");

        this.executesPlayer((sender, args) -> {
                    teleportManager.teleportWithCountdown(sender, new PlayerTeleportCountdownTask(
                            INSTANCE,
                            Set.of(sender),
                            4,
                            new int[]{4, 3, 2},
                            secs -> {
                                sounds.get("player-spawn-tp-countdown").play(sender);
                                return ColorUtils.color(
                                        MLPMessages.PLAYER_SPAWN_TP_COUNTDOWN.get(),
                                        Placeholder.unparsed("time", String.valueOf(secs - 1))
                                );
                            },
                            completionReason -> {
                                if (completionReason == Task.CompletionReason.CANCELLED) {
                                    sounds.get("player-spawn-tp-countdown-cancelled").play(sender);
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_SPAWN_TP_COUNTDOWN_CANCELLED.get()
                                    ));
                                    return;
                                }

                                sounds.get("player-spawn-tp").play(sender);
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_SPAWN_TP.get()));
                                teleportManager.teleportToServerSpawn(sender, ProtocolServerType.LOBBY);
                            }
                    ));
                })
                .thenNestedWithUsage(
                        new LiteralArgument("set")
                                .withPermission("mlp.admin.command.spawn.set"),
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
                                            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_COMMAND_ONLY.get()));
                                            return;
                                        }
                                    }

                                    WorldManagerConfig.SPAWN_LOCATION.set(loc);
                                    sender.sendMessage(ColorUtils.color(MLPMessages.SPAWN_SET.get()));
                                })
                );
    }
}
