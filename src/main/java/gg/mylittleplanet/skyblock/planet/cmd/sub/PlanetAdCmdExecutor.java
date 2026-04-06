package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import gg.mylittleplanet.skyblock.planet.advertisement.gui.PlanetAdvertisementGUI;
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

public class PlanetAdCmdExecutor extends PlanetCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlanetAdvertisementBidManager BID_MANAGER = INSTANCE.getPlanetAdvertisementBidManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-ad"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-ad-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(sender.getUniqueId());

            if (!BID_MANAGER.isActive()) {
                sender.sendMessage(ColorUtils.color(MLPMessages.BIDS_NOT_ACTIVE.get()));
                return;
            }

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_ad_cmd",
                    sender,
                    planetId,
                    planetInstance ->
                            this.openGui(RemotePlanetData.of(planetInstance.getPlanetData()), sender),
                    (server, remotePlanetData) ->
                            this.openGui(remotePlanetData, sender),
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-ad", 3000),
                    true
            );
        }));
    }

    private void openGui(RemotePlanetData remotePlanetData, Player sender) {
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 ->
                new PlanetAdvertisementGUI(remotePlanetData.getPlanetId()).show(sender)
        ));
    }
}
