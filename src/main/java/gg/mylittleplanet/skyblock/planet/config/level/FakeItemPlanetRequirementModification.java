package gg.mylittleplanet.skyblock.planet.config.level;  // Adjust package to match fake2

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.item.fake.FakeItemModification;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME not registered and might not work like the previous one
public class FakeItemPlanetRequirementModification extends FakeItemModification<FakeItemPlanetRequirementConfig> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetLevelConfigManager levelConfigManager = INSTANCE.getPlanetLevelConfigManager();

    public FakeItemPlanetRequirementModification(int orderIndex) {
        super("planet_requirement", FakeItemPlanetRequirementConfig.class, orderIndex);
    }

    @Override
    public void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        final UUID planetId = playerManager.getPlanetIdForPlayer(player.getPlayerId());
        final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        final int currentLevel = planetData == null ? 0 : planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);

        final int requiredLevel = levelConfigManager.getData().getRequiredLevel(data.getMaterial(), data.getItemMeta());
        if (requiredLevel == -1 || currentLevel >= requiredLevel) return;

        final var loreBuilder = data.getLoreBuilder();
        final var config = this.getConfig();

        for (String line : config.getLockedLore()) {
            final Component colored = ColorUtils.color(
                    getLorePrefix() + line,
                    Placeholder.parsed("level", String.valueOf(requiredLevel)),
                    Placeholder.parsed("current_level", String.valueOf(currentLevel))  // Optional extra
            );
            loreBuilder.addLine(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }

        loreBuilder.apply();
        data.setItemMeta(data.getItemMeta());
    }
}
