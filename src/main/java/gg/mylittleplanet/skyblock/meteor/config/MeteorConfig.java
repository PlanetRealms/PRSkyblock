package gg.mylittleplanet.skyblock.meteor.config;

import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import org.bukkit.Material;

import java.io.File;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MeteorConfig extends ConfigPropertyClass {

    public MeteorConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "meteors/config.yml")));
    }

    public static final ConfigProperty<Boolean> METEOR_ENABLED = new ConfigProperty<>("meteor-enabled");
    public static final ConfigProperty<String> METEOR_WORLD = new ConfigProperty<>("meteor-world");
    public static final ConfigProperty<Integer> METEOR_MIN_TIME = new ConfigProperty<>("meteor-min-time");
    public static final ConfigProperty<Integer> METEOR_MAX_TIME = new ConfigProperty<>("meteor-max-time");
    public static final ConfigProperty<Integer> METEOR_RADIUS = new ConfigProperty<>("meteor-radius");
    public static final ConfigProperty<Integer> METEOR_SPAWN_HEIGHT = new ConfigProperty<>("meteor-spawn-height");
    public static final ConfigProperty<Double> METEOR_SPEED = new ConfigProperty<>("meteor-speed");
    public static final ConfigProperty<Material> LUCKY_BLOCK = new ConfigProperty<>("lucky-block", config ->
            Material.getMaterial(config.getString("lucky-block"))
    );
    public static final ConfigProperty<String> LUCKY_BLOCK_LOOT_TABLE = new ConfigProperty<>("lucky-block-loot-table");
    public static final ConfigProperty<Integer> REWARD_TOP_PLAYERS_AMOUNT = new ConfigProperty<>("reward-top-players-amount");
    public static final ConfigProperty<List<String>> REWARD_ACTIONS = new ConfigProperty<>("reward-actions");
}
