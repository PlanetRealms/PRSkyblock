package com.planetrealms.skyblock.planet.config.level;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.item.fake.FakeItemData;
import com.planetrealms.skyblock.item.fake.FakeItemModification;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class FakeItemPlanetUnlockedRegionModification extends FakeItemModification<FakeItemPlanetUnlockedRegionRequirementConfig> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    public FakeItemPlanetUnlockedRegionModification(int orderIndex) {
        super("planet_unlocked_region", FakeItemPlanetUnlockedRegionRequirementConfig.class, orderIndex);
    }

    @Override
    public void apply(@NotNull PRPlayer player, @NotNull FakeItemData data) {
        final UUID planetId = playerManager.getPlanetIdForPlayer(player.getPlayerId());
        final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        
        final String requiredRegion = planetData.getPlanetConfig().regionsConfig().getRequiredRegion(data.getMaterial(), data.getItemMeta());
        if (requiredRegion == null) return;
        
        final var loreBuilder = data.getLoreBuilder();
        final var config = this.getConfig();
        
        if (planetData.getUnlockedRegions().contains(requiredRegion)) {
            for (String line : config.getUnlockedLore()) {
                final Component colored = ColorUtils.color(
                        line,
                        Placeholder.parsed("region", requiredRegion)
                );
                loreBuilder.addLine(this.getLorePrefix(), colored);
            }
        } else {
            for (String line : config.getLockedLore()) {
                final Component colored = ColorUtils.color(
                        line,
                        Placeholder.parsed("region", requiredRegion)
                );
                loreBuilder.addLine(this.getLorePrefix(), colored);
            }
        }

        loreBuilder.apply();
    }
}
