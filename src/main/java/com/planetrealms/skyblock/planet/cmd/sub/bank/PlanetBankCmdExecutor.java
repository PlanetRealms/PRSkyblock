package com.planetrealms.skyblock.planet.cmd.sub.bank;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.bank.gui.PlanetBankGUI;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetBankCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-bank"))
            return;
        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-bank-gui-open", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_bank_cmd",
                    sender,
                    planetId,
                    planetInstance ->
                            this.openGui(RemotePlanetData.of(planetInstance.getPlanetData()), sender),
                    (server, remotePlanetData) ->
                            this.openGui(remotePlanetData, sender),
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-bank", 3000),
                    true
            );
        }));
    }

    private void openGui(RemotePlanetData planetData, Player sender) {
        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                planetData,
                PlanetMemberSettingImpl.ACCESS_PLANET_BANK
        )) return;

        final PlanetBankGUI gui = new PlanetBankGUI(planetData);
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 -> {
            gui.show(sender);
            SOUNDS.get("planet-bank-gui-open").play(sender);
        }));
    }
}
