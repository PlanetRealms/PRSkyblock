package gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.CROPS_FARMED_CONFIG;

@Getter
public class CropsFarmedSource extends PlanetPointsSource<CropsFarmedContext> {
    private final @NotNull Map<@NotNull String, @NotNull Integer> cropsFarmed;

    public CropsFarmedSource() {
        super(PlanetPointsSourceType.CROPS_FARMED);
        this.cropsFarmed = new HashMap<>();
    }

    public CropsFarmedSource(@NotNull Map<@NotNull String, @NotNull Integer> blocksBroken) {
        super(PlanetPointsSourceType.CROPS_FARMED);
        this.cropsFarmed = blocksBroken;
    }

    @Override
    public int getTotalPoints() {
        return this.cropsFarmed.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull CropsFarmedContext context) {
        final Material material = context.getMaterial();
        final int points = context.getPoints();

        final SkillLevelManager levelManager = CROPS_FARMED_CONFIG.get(material).levelManager();

        final int previous = this.cropsFarmed.getOrDefault(material.name(), 0);
        final int previousLevel = levelManager.getLevel(previous).level();

        final int newXp = previous + points;
        final int newLevel = levelManager.getLevel(newXp).level();
        if (newLevel > previousLevel) {
            final Set<Player> players = data.getOnlineMembers(true);
            for (int i = previousLevel + 1; i <= newLevel; i++) {
                final ConfigSound sound = MLPSkyblock.INSTANCE.getSounds().get("planet-skill-level-up");
                for (Player player : players) {
                    player.sendMessage(ColorUtils.color(MLPMessages.PLANET_SKILL_LEVEL_UP.getValue(),
                            Placeholder.parsed("level", i + ""),
                            Placeholder.parsed("skill", "Mining"),
                            Placeholder.parsed("type", WordUtils.capitalizeFully(material.name().replace("_", " ")))));
                    sound.play(player);
                }
            }
        }

        this.cropsFarmed.put(material.name(), newXp);
    }
}
