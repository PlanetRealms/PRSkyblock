package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.boosters.gui.PlanetBoostersGUI;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBoostersCmdExecutor extends PlanetCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-boosters"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-boosters-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(sender.getUniqueId());

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_boosters_cmd",
                    sender,
                    planetId,
                    planetInstance ->
                            this.openGui(RemotePlanetData.of(planetInstance.getPlanetData()), sender),
                    (server, remotePlanetData) ->
                            this.openGui(remotePlanetData, sender),
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-boosters", 3000),
                    true
            );
        }));
    }

    private void openGui(RemotePlanetData remotePlanetData, Player sender) {
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 ->
                new PlanetBoostersGUI(remotePlanetData).show(sender)
        ));
    }
}
