package gg.mylittleplanet.skyblock.actions.context;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlanetActionContext extends PlayerActionContext {
    private final @NotNull PlanetInstance planetInstance;

    public PlanetActionContext(@NotNull MLPPlayer player, @NotNull PlanetInstance planetInstance) {
        super(player);
        this.planetInstance = planetInstance;
    }

    @Override
    public void addPlaceholders(@NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        super.addPlaceholders(runtimePlaceholders);

        runtimePlaceholders.put("<planet_owner_uuid>", planetInstance.getPlanetId().toString());
        runtimePlaceholders.put("<planet_points>", String.valueOf(planetInstance.getPlanetData().getTotalPoints()));
        runtimePlaceholders.put("<planet_upgrade>", String.valueOf(planetInstance.getPlanetData().getPlanetSizeUpgrade()));
    }
}
