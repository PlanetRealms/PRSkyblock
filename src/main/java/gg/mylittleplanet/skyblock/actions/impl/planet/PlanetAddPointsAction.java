package gg.mylittleplanet.skyblock.actions.impl.planet;

import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.PlanetActionContext;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlanetAddPointsAction extends CustomAction<PlanetActionContext> {
    @Override
    public boolean runAction(@NotNull PlanetActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final Player player = contextType.getPlayer().getOnlinePlayer();
        if (player == null) return false;

        final int points = Integer.parseInt(args[0]);

        final PlanetInstance planet = contextType.getPlanetInstance();
        planet.getPlanetData().setPlanetPoints(planet.getPlanetData().getPlanetPoints() + points);
        return true;
    }

    @Override
    public @NotNull Class<PlanetActionContext> getContextClass() {
        return PlanetActionContext.class;
    }
}
