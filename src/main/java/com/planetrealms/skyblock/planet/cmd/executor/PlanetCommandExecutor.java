package com.planetrealms.skyblock.planet.cmd.executor;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commandapi.executors.PlayerCommandExecutor;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

// To be extended by any planet commands, that way no planet commands can be used if
// all planet servers are offline.
public abstract class PlanetCommandExecutor implements PlayerCommandExecutor {
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();

    @Override
    public final void run(Player sender, CommandArguments args) {
        if (this.remoteServerManager.isServerTypeAvailable(ProtocolServerType.PLANETS)) {
            this.execute(sender, args);
            return;
        }

        DEBUG_LOGGER.error(
                DebugSourceImpl.SERVER_CONNECTION,
                sender,
                "Unable to find online planet servers for handling a planet command."
        );
    }

    public abstract void execute(@NotNull Player sender, @NotNull CommandArguments args);
}
