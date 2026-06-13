package com.planetrealms.skyblock.planet.mobs.head;

import com.planetrealms.toolkit.builder.SkullCreator;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.Map;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Configuration for mob heads.
 * This configuration file contains settings that apply to the mob heads.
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
