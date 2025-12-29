package gg.mylittleplanet.skyblock.spawn;

import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.proxy.proxy_bound.event.player.ProxyPlayerRedirectEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class SpawnUtils {

    public static void teleportToSpawn(@NotNull Player sender) {
        if (MLPConfig.SERVER_TYPE.get() == RemoteServerType.LOBBY) {
            sender.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
            return;
        }

        INSTANCE.getProxyEventBus().post(new ProxyPlayerRedirectEvent(
                sender.getUniqueId(),
                RemoteServerType.LOBBY,
                true
        ));
    }
}
