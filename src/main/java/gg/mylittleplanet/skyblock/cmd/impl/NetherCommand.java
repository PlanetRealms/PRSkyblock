package gg.mylittleplanet.skyblock.cmd.impl;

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

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class NetherCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public NetherCommand() {
        super("nether");

        this.executesPlayer((sender, args) -> {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_NETHER_TP.get()));
            this.sounds.get("player-nether-tp").play(sender);
            if (MLPConfig.SERVER_TYPE.get() == RemoteServerType.NETHER) {
                sender.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                return;
            }

            INSTANCE.getProxyEventBus().post(new ProxyPlayerRedirectEvent(
                    sender.getUniqueId(),
                    RemoteServerType.NETHER,
                    true
            ));
        });
    }
}
