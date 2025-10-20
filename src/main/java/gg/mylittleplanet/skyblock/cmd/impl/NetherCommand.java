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
public class NetherCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public NetherCommand() {
        super("nether");

        this.executesPlayer((sender, args) -> {
                    sender.teleportAsync(WorldManagerConfig.NETHER_LOCATION.get());
                    sounds.get("player-nether-tp").play(sender);
                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_NETHER_TP.get()));
                })
                .thenNestedWithUsage(
                        new LiteralArgument("set")
                                .withPermission("mlp.admin.command.nether.set"),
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

                                    WorldManagerConfig.NETHER_LOCATION.set(loc);
                                    sender.sendMessage(ColorUtils.color(MLPMessages.NETHER_SET.get()));
                                })
                );
    }
}
