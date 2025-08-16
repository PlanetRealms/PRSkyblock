package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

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

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.BLOCKS_BROKEN_CONFIG;

@Getter
public class BlocksBrokenSource extends PlanetPointsSource<BlocksBrokenContext> {
    private final @NotNull Map<@NotNull String, @NotNull Integer> blocksBroken;

    public BlocksBrokenSource() {
        super(PlanetPointsSourceType.BLOCKS_BROKEN);
        this.blocksBroken = new HashMap<>();
    }

    public BlocksBrokenSource(@NotNull Map<@NotNull String, @NotNull Integer> blocksBroken) {
        super(PlanetPointsSourceType.BLOCKS_BROKEN);
        this.blocksBroken = blocksBroken;
    }

    @Override
    public int getTotalPoints() {
        return blocksBroken.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull BlocksBrokenContext context) {
        final Material material = context.getMaterial();
        final int points = context.getPoints();

        final SkillLevelManager levelManager = BLOCKS_BROKEN_CONFIG.get(material).levelManager();

        final int previous = this.blocksBroken.getOrDefault(material.name(), 0);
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

        this.blocksBroken.put(material.name(), newXp);
    }
}
