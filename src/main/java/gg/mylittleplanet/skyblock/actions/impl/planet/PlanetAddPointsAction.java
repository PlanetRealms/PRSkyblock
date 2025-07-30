package gg.mylittleplanet.skyblock.actions.impl.planet;

import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.PlanetActionContext;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.points.PlanetPointsSource;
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

        final PlanetPointsSource source = PlanetPointsSource.valueOf(args[0].toUpperCase());
        final int points = Integer.parseInt(args[1]);

        final PlanetInstance planet = contextType.getPlanetInstance();
        planet.getPlanetData().setPlanetPoints(source, planet.getPlanetData().getPlanetPoints(source) + points);
        return true;
    }

    @Override
    public @NotNull Class<PlanetActionContext> getContextClass() {
        return PlanetActionContext.class;
    }
}
