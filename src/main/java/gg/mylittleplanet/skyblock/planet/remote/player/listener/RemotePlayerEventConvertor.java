package gg.mylittleplanet.skyblock.planet.remote.player.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import org.bukkit.event.Listener;

@MLPListener
public class RemotePlayerEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    // we are not handling player join and quit here because the MLPPlayerListener needs to handle it first
    // and change some stuff and because it's async this could technically run before it and cause issues
}
