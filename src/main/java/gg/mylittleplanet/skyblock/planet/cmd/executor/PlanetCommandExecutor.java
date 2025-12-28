package gg.mylittleplanet.skyblock.planet.cmd.executor;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// To be extended by any planet commands, that way no planet commands can be used if
// all planet servers are offline.
public abstract class PlanetCommandExecutor implements PlayerCommandExecutor {
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();

    @Override
    public final void run(Player sender, CommandArguments args) {
        if (this.remoteServerManager.isServerTypeAvailable(RemoteServerType.PLANETS)) {
            this.execute(sender, args);
            return;
        }

        ErrorLog.unexpectedError(
                DebugSource.PLANET_COMMANDS,
                sender,
                "Unable to find online planet servers for handling a planet command."
        );
    }

    public abstract void execute(@NotNull Player sender, @NotNull CommandArguments args);
}
