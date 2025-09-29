package gg.mylittleplanet.skyblock.planet.cmd.sub.bank;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.bank.gui.PlanetBankGUI;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBankCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void run(Player sender, CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-bank"))
            return;
        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-bank-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

            RemotePlanetData remotePlanetData;
            if (targetServer != null) {
                remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);
            } else {
                final PlanetData planetData = PLANET_DATA_MANAGER.getWithMessage(sender, planetId, false);
                if (planetData == null) {
                    COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-bank", 3000);
                    return;
                }

                remotePlanetData = RemotePlanetData.of(planetData);
            }

            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                    sender,
                    remotePlanetData,
                    PlanetMemberSettingImpl.ACCESS_PLANET_BANK
            )) return;

            final PlanetBankGUI gui = new PlanetBankGUI(remotePlanetData);
            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                gui.show(sender);
                SOUNDS.get("planet-bank-gui-open").play(sender);
            }));
        }));
    }
}
