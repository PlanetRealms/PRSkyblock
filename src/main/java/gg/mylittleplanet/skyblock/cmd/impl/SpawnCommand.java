package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.LocationArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.proxy.proxy_bound.event.player.ProxyPlayerRedirectEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Optional;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class SpawnCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public SpawnCommand() {
        super("spawn");

        this.executesPlayer((sender, args) -> {
                    sounds.get("player-spawn-tp").play(sender);
                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_SPAWN_TP.get()));

                    if (MLPConfig.SERVER_TYPE.get() == RemoteServerType.LOBBY) {
                        sender.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                        return;
                    }

                    INSTANCE.getProxyEventBus().post(new ProxyPlayerRedirectEvent(
                            sender.getUniqueId(),
                            RemoteServerType.LOBBY,
                            true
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
