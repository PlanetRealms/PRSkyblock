package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import com.planetrealms.skyblock.planet.region.gui.PlanetRegionConfirmUnlockGUI;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.gui.PlanetRegionUnlockGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Opens region interfaces: objectives GUI for owned regions, confirm unlock GUI
 * for adjacent (available or unmet) regions, or informs the player if locked.
 */
@NotNullByDefault
public final class PlanetRegionOpenCmdExecutor extends PlanetCommandExecutor {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void execute(Player sender, CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-region")
                || !COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-region-open", 1000))
            return;

        final String regionId = args.getUnchecked(0);
        final Optional<String> periodName = args.getOptionalUnchecked(1);
        final PlanetRegionProgress.Period period = periodName
                .map(name -> switch (name.toLowerCase(Locale.ROOT)) {
                    case "daily" -> PlanetRegionProgress.Period.DAILY;
                    case "weekly" -> PlanetRegionProgress.Period.WEEKLY;
                    default -> PlanetRegionProgress.Period.ONCE;
                })
                .orElse(PlanetRegionProgress.Period.ONCE);

        final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);
        final PRPlayer player = PLAYER_MANAGER.getFromCache(playerId);

        PLANET_MANAGER.runActionLocalOrRemoteSync(
                "planet_region_open_cmd",
                sender,
                planetId,
                planet -> this.handleRegion(player, RemotePlanetData.of(planet.getPlanetData()), sender, regionId, period),
                (_, data) -> this.handleRegion(player, data, sender, regionId, period),
                () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-region", 3000),
                true
        );
    }

    private void handleRegion(PRPlayer player, RemotePlanetData data, Player viewer, String regionId, PlanetRegionProgress.Period period) {
        final PlanetRegionsConfig config = data.getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = config.getRegions().get(regionId);
        if (region == null) {
            viewer.sendMessage(ColorUtils.color("<red>Unknown region: <white>" + regionId));
            return;
        }

        final boolean isOwned = data.getUnlockedRegions().contains(regionId);
        final boolean isAdjacent = config.canUnlock(data.getUnlockedRegions(), regionId);

        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, _ -> {
            if (!viewer.isOnline()) return;

            if (isOwned) {
                final var sound = INSTANCE.getSounds().get("planet-region-gui-open");
                sound.play(viewer);
                new PlanetRegionUnlockGUI(player, data.getPlanetId(), regionId, period).show(viewer);
            } else if (isAdjacent) {
                final var sound = INSTANCE.getSounds().get("planet-region-gui-open");
                sound.play(viewer);
                new PlanetRegionConfirmUnlockGUI(player, data.getPlanetId(), regionId).show(viewer);
            } else {
                viewer.sendMessage(ColorUtils.color(PRMessages.PLANET_REGION_NOT_ADJACENT.get()));
                final var sound = INSTANCE.getSounds().get("planet-region-not-adjacent");
                sound.play(viewer);
            }
        }));
    }
}
