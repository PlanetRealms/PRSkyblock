package gg.mylittleplanet.skyblock.planet.member.home.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.home.PlanetMemberHome;
import gg.mylittleplanet.skyblock.planet.member.home.cmd.arg.PlanetMemberHomeArgument;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class HomeCommand extends CommandAPICommand {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public HomeCommand() {
        super("home");

        this.withArguments(new PlanetMemberHomeArgument())
                .executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();
                    final PlanetMemberHome planetHome = args.getUnchecked(0);

                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                        final MLPPlayer player = playerManager.get(playerId);
                        final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        // FIXME either teleport here (maybe even load the planet if not loaded)
                        //  or send a request to the remote server to teleport the player
                        //  if the planet is loaded there
                    }));
                });
    }
}
