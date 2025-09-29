package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinGUI;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBinCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void run(Player sender, CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-bin-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);
            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

            if (targetServer != null) {
                sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.get()));
                SOUNDS.get("not-on-planet").play(sender);
                return;
            }

            final PlanetInstance planet = PLANET_MANAGER.get(planetId);
            // planet is not created or loaded or the player is not on the planet world
            if (planet == null || !sender.getWorld().equals(planet.getWorldInstance().getBukkitWorld())) {
                sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.get()));
                SOUNDS.get("not-on-planet").play(sender);
                return;
            }

            final PlanetData planetData = planet.getPlanetData();

            // pre-load it here so that the calculations are done async
            // this is because the gui initialization uses synchronized
            // so it can technically block the thread
            final PlanetBinGUI gui = new PlanetBinGUI(planetData);
            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                gui.show(sender);
                SOUNDS.get("planet-bin-gui-open").play(sender);
            }));
        }));
    }
}
