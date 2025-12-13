package gg.mylittleplanet.skyblock.planet.config.level;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.FakeItemApplier;
import gg.mylittleplanet.skyblock.item.FakeItemData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class FakeItemRequirementApplier implements FakeItemApplier {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull FakeItemData fakeItemData) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(mlpPlayer.getPlayerId());
        final RemotePlanetData planetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (planetData == null) return;

        final PlanetLevelConfig levelUpgrades = planetData.getPlanetConfig().levelConfig();
        // FIXME this needs to work even when planet is not yet created though!!!
        final int requiredLevel = levelUpgrades.getRequiredLevel(fakeItemData.material());
        if (requiredLevel == -1) return;

        final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);
        if (currentLevel >= requiredLevel) return;

        final var meta = fakeItemData.itemMeta();
        levelUpgrades.getLockedLore().forEach(line -> {
            final Component colored = ColorUtils.color(
                    "§z" + line,
                    Placeholder.parsed("level", String.valueOf(requiredLevel))
            );

            final List<Component> lore = meta.hasLore() ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            lore.add(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
            meta.lore(lore);
        });
    }
}
