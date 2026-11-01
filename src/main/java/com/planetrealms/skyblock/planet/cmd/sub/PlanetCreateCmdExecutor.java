package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.skyblock.planet.PlanetCreationService;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetCreateCmdExecutor extends PlanetCommandExecutor {
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String template = args.getUnchecked(0);
        assert template != null;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-create", 2500))
            return;

        PlanetCreationService.createAndJoin(sender, template);
    }
}
