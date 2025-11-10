package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import gg.mylittleplanet.skyblock.planet.advertisement.gui.PlanetAdvertisementGUI;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetAdCmdExecutor implements PlayerCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PlanetAdvertisementBidManager BID_MANAGER = INSTANCE.getPlanetAdvertisementBidManager();

    @Override
    public void run(Player sender, CommandArguments args)  {
        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-ad"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-ad-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(sender.getUniqueId());

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            if (targetServer == null) {
                final PlanetData planetData = PLANET_DATA_MANAGER.getWithMessage(sender, planetId, false);
                if (planetData == null) {
                    COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-ad", 3000);
                    return;
                }
            }

            if (!BID_MANAGER.isActive()) {
                sender.sendMessage(ColorUtils.color(MLPMessages.BIDS_NOT_ACTIVE.get()));
                return;
            }


            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 ->
                    new PlanetAdvertisementGUI(planetId).show(sender)
            ));
        }));
    }
}
