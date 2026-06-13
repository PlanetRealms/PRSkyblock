package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.settings.PlanetSettingsGUI;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetSettingsCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-settings"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-settings-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_settings_cmd",
                    sender,
                    planetId,
                    planetInstance ->
                            this.openGui(RemotePlanetData.of(planetInstance.getPlanetData()), sender),
                    (server, remotePlanetData) ->
                            this.openGui(remotePlanetData, sender),
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-settings", 3000),
                    true
            );
        }));
    }

    private void openGui(RemotePlanetData remotePlanetData, Player sender) {
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 ->
                new PlanetSettingsGUI(remotePlanetData.getPlanetId()).show(sender)
        ));
    }
}
