package com.planetrealms.skyblock.actions.context;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class RemotePlanetActionContext extends PlayerActionContext {
    private final @NotNull RemotePlanetData remotePlanetData;

    public RemotePlanetActionContext(@NotNull PRPlayer player, @NotNull RemotePlanetData remotePlanetData) {
        super(player);
        this.remotePlanetData = remotePlanetData;
    }

    @Override
    public void addPlaceholders(@NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        super.addPlaceholders(runtimePlaceholders);

        runtimePlaceholders.put("<planet_uuid>", remotePlanetData.getPlanetId().toString());
        runtimePlaceholders.put("<planet_points>", String.valueOf(remotePlanetData.getPoints().getTotalPoints()));
        runtimePlaceholders.put("<planet_level>", String.valueOf(remotePlanetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL)));
    }
}
