package gg.mylittleplanet.skyblock.planet.config.level;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.FakeItemStackApplier;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class FakeItemRequirementApplier implements FakeItemStackApplier {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull ItemStack itemStack) {
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(mlpPlayer.getPlayerId());
        final RemotePlanetData planetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (planetData == null) return;

        final PlanetLevelConfig levelUpgrades = planetData.getPlanetConfig().levelConfig();
        final int requiredLevel = levelUpgrades.getRequiredLevel(itemStack.getType());
        if (requiredLevel == -1) return;

        final int currentLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);
        if (currentLevel >= requiredLevel) return;

        itemStack.editMeta(meta -> levelUpgrades.getLockedLore().forEach(line -> {
            final Component colored = ColorUtils.color(
                    line,
                    Placeholder.parsed("level", String.valueOf(requiredLevel))
            );

            final List<Component> lore = meta.hasLore() ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            lore.add(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
            meta.lore(lore);
        }));
    }
}
