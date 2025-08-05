package gg.mylittleplanet.skyblock.planet.member.home.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.home.PlanetMemberHome;
import gg.mylittleplanet.skyblock.planet.member.home.cmd.arg.PlanetMemberHomeArgument;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class DelHomeCommand extends CommandAPICommand {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public DelHomeCommand() {
        super("delhome");

        this.withArguments(new PlanetMemberHomeArgument())
                .executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();
                    final PlanetMemberHome planetHome = args.getUnchecked(0);

                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-set-home"))
                        return;

                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-del-player-home", 1500))
                        return;

                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                        // the player is definitely on this server. It's safe to call this since it should
                        final MLPPlayer player = playerManager.get(playerId);

                        final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        // FIXME either delete from local planet data or remote planet data and update ALL servers
                    }));
                });
    }
}
