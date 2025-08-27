package gg.mylittleplanet.skyblock.pet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.egg.PetEggItemPDC;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItem;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItemRegistry;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.io.File;

@ConfigPropertyClass
public class PetConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "pet/pet_global_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final BehaviourItem PET_EGG_ITEM = BehaviourItem.builder(
                    "pet_egg",
                    new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("egg-item"))
                            .builder()
                            .pdcKey(PetEggItemPDC.INSTANCE, true)
                            .build()
            )
            // FIXME create separate methods to handle this
            .onPlace(event -> {
                event.setCancelled(true);

                final Player player = event.getPlayer();
                player.getInventory().removeItem(event.getItemInHand());
                player.getWorld().spawnEntity(event.getBlock().getLocation(), EntityType.ARMOR_STAND);
            })
            .create(BehaviourItemRegistry.DEFAULT);
}
