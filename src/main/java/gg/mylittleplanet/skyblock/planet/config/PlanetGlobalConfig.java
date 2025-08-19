package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevel;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
@ConfigPropertyClass
public class PlanetGlobalConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "planet/planet_global_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static class PlanetInvite {
        public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>(CONFIG_FILE, "planet-invite.expire-time");
    }

    public static class Leaderboard {
        public static final ConfigProperty<Integer> REFRESH_TIME = new ConfigProperty<>(CONFIG_FILE, "leaderboard.refresh-time");
        public static final ConfigItemBuilder PLANET_ENTRY = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("leaderboard.planet-entry"));
    }

    public static class Skills {
        public static final Map<String, SkillConfig> ENTITY_KILLS_CONFIG = new HashMap<>();
        public static final Map<String, SkillConfig> BLOCKS_BROKEN_CONFIG = new HashMap<>();
        public static final Map<String, SkillConfig> CROPS_FARMED_CONFIG = new HashMap<>();

        static {
            for (String key : CONFIG_FILE.getConfigurationSection("skills.slaying").getKeys(false)) {
                final ConfigurationSection section = CONFIG_FILE.getConfigurationSection("skills.slaying." + key);

                final int points = section.getInt("points");
                final ConfigItemBuilder builder = new ConfigItemBuilder(section.getConfigurationSection("item"));

                ENTITY_KILLS_CONFIG.put(key, new SkillConfig(points, builder,getSkillLevelManager(section)));
            }


            for (String key : CONFIG_FILE.getConfigurationSection("skills.mining").getKeys(false)) {
                final ConfigurationSection section = CONFIG_FILE.getConfigurationSection("skills.mining." + key);

                final int points = section.getInt("points");
                final ConfigItemBuilder builder = new ConfigItemBuilder(section.getConfigurationSection("item"));

                BLOCKS_BROKEN_CONFIG.put(key, new SkillConfig(points, builder, getSkillLevelManager(section)));
            }

            for (String key : CONFIG_FILE.getConfigurationSection("skills.farming").getKeys(false)) {
                final ConfigurationSection section = CONFIG_FILE.getConfigurationSection("skills.farming." + key);

                final int points = section.getInt("points");
                final ConfigItemBuilder builder = new ConfigItemBuilder(section.getConfigurationSection("item"));

                CROPS_FARMED_CONFIG.put(key, new SkillConfig(points, builder, getSkillLevelManager(section)));
            }
        }

        private static @NotNull SkillLevelManager getSkillLevelManager(@NotNull ConfigurationSection section) {
            return new SkillLevelManager() {
                @Override
                protected void fill() {
                    for (String levelKey : section.getConfigurationSection("levels").getKeys(false)) {
                        final int level = Integer.parseInt(levelKey);
                        final ConfigurationSection levelSection = section.getConfigurationSection("levels." + levelKey);

                        final int xp = levelSection.getInt("xp");
                        final List<String> actions = levelSection.getStringList("actions");

                        this.add(level, new SkillLevel(xp, actions));
                    }
                }
            };
        }

        public static final ConfigItemBuilder SLAYING_SKILL = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.skills.slaying"));
        public static final ConfigItemBuilder MINING_SKILL = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.skills.mining"));
        public static final ConfigItemBuilder FARMING_SKILL = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.skills.farming"));

        public record SkillConfig(int points,
                                   @NotNull ConfigItemBuilder item,
                                   @NotNull SkillLevelManager levelManager) {}
    }
}
