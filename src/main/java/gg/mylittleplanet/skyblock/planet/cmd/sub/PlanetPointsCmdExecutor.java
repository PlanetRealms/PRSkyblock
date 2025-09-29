package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.points.gui.PlanetPointsGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetPointsCmdExecutor implements PlayerCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();

    @Override
    public void run(Player sender, CommandArguments args)  {
        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-points"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-points-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(sender.getUniqueId());

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            if (targetServer == null) {
                final PlanetData planetData = PLANET_DATA_MANAGER.getWithMessage(sender, planetId, false);
                if (planetData == null) {
                    COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-points", 3000);
                    return;
                }
            }

            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 ->
                    new PlanetPointsGUI(planetId).show(sender)
            ));
        }));
    }
}
