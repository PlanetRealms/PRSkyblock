package gg.mylittleplanet.skyblock.planet.mobs.head;

import gg.mylittleplanet.toolkit.builder.SkullCreator;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.Map;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Configuration for auction house.
 * This configuration file contains settings that apply to the auction house.
 */
public class MobHeadConfig extends ConfigPropertyClass {

    public MobHeadConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "mob_heads.yml")));
    }

    public static final ConfigProperty<Map<EntityType, ItemStack>> MOB_HEADS = new ConfigProperty<>("mob-heads", config -> {
        final ConfigurationSection section = config.getConfigurationSection("mob-heads");

        if (section == null)
            throw new IllegalStateException("No mob heads configured");

        return section.getKeys(false).stream()
                .collect(Collectors.toMap(
                        EntityType::valueOf,
                        key -> SkullCreator.itemFromBase64(section.getString(key))
                ));
    });
    public static final ConfigProperty<String> MOB_HEAD_NAME = new ConfigProperty<>("mob-head-name");
}
