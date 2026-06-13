package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.skyblock.leaderboard.gui.PlanetLeaderboardGUI;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetTopCmdExecutor extends PlanetCommandExecutor {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args)  {
        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-top-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(sender.getUniqueId());
            final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(planetId, false);

            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 ->
                    new PlanetLeaderboardGUI(remotePlanetData, 0).show(sender)
            ));
        }));
    }
}
