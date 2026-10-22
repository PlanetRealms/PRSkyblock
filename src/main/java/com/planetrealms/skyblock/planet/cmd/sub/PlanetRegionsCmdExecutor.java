package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.region.gui.PlanetRegionsGUI;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public final class PlanetRegionsCmdExecutor extends PlanetCommandExecutor {

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();
        final var cooldown = INSTANCE.getPlayerActionCooldownManager();
        if (cooldown.handleActionCooldown(sender, "planet-not-created-regions")
                || !cooldown.addAndHandleActionCooldown(sender, "planet-regions-gui-open", 1500))
            return;

        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> {
            final var players = INSTANCE.getPlayerManager();
            final UUID planetId = players.getPlanetIdForPlayer(playerId);
            final PRPlayer player = players.getFromCache(playerId);

            INSTANCE.getPlanetManager().runActionLocalOrRemoteSync(
                    "planet_regions_cmd", sender, planetId,
                    planet -> this.openGui(player, RemotePlanetData.of(planet.getPlanetData()), sender),
                    (server, data) -> this.openGui(player, data, sender),
                    () -> cooldown.addActionCooldown(sender, "planet-not-created-regions", 3000),
                    true
            );
        }));
    }

    private void openGui(PRPlayer player, RemotePlanetData data, Player viewer) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            if (viewer.isOnline())
                new PlanetRegionsGUI(player, data.getPlanetId()).show(viewer);
        }));
    }
}
