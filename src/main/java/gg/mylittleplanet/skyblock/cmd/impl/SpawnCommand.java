package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.LocationArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Location;

@MLPCommand
public class SpawnCommand extends CommandAPICommand {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public SpawnCommand() {
        super("spawn");

        this.executesPlayer((sender, args) -> {
                    sender.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                    sounds.get("spawn-tp").play(sender);
                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_SPAWN_TP.get()));
                })
                .withSubcommand(new CommandAPICommand("set")
                        .withPermission("mlp.admin.command.spawn.set")
                        .withArguments(
                                new LocationArgument("location")
                                        .setOptional(true)
                        )
                        .executesPlayer((sender, args) -> {
                            final Location location = args.getOrDefaultUnchecked(0, sender.getLocation());

                            WorldManagerConfig.SPAWN_LOCATION.set(location);

                            // FIXME add sound and msg
                        })
                );
    }
}
