package com.planetrealms.skyblock.planet.config.level;  // Adjust package to match fake2

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.item.fake.FakeItemData;
import com.planetrealms.skyblock.item.fake.FakeItemModification;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class FakeItemPlanetLevelRequirementModification extends FakeItemModification<FakeItemPlanetLevelRequirementConfig> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetLevelConfigManager levelConfigManager = INSTANCE.getPlanetLevelConfigManager();

    public FakeItemPlanetLevelRequirementModification(int orderIndex) {
        super("planet_level_requirement", FakeItemPlanetLevelRequirementConfig.class, orderIndex);
    }

    @Override
    public void apply(@NotNull PRPlayer player, @NotNull FakeItemData data) {
        final UUID planetId = playerManager.getPlanetIdForPlayer(player.getPlayerId());
        final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        final int currentLevel = planetData == null ? 1 : planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);

        final int requiredLevel = levelConfigManager.getData().getRequiredLevel(data.getMaterial(), data.getItemMeta());
        if (requiredLevel == -1 || currentLevel >= requiredLevel) return;

        final var loreBuilder = data.getLoreBuilder();
        final var config = this.getConfig();

        for (String line : config.getLockedLore()) {
            final Component colored = ColorUtils.color(
                    line,
                    Placeholder.parsed("level", String.valueOf(requiredLevel)),
                    Placeholder.parsed("current_level", String.valueOf(currentLevel))
            );
            loreBuilder.addLine(this.getLorePrefix(), colored);
        }

        loreBuilder.apply();
    }
}
