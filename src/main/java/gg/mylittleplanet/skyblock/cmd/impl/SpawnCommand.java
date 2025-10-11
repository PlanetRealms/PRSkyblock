package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.LocationArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Optional;

@MLPCommand
public class SpawnCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    // FIXME on dead teleport to spawn
    public SpawnCommand() {
        super("spawn");

        this.executesPlayer((sender, args) -> {
                    sender.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                    sounds.get("player-spawn-tp").play(sender);
                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_SPAWN_TP.get()));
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
