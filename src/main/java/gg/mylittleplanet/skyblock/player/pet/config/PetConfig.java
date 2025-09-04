package gg.mylittleplanet.skyblock.player.pet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggItemPDC;
import gg.mylittleplanet.skyblock.player.pet.egg.listener.PetEggPlaceHandler;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItem;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItemRegistry;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;

@ConfigPropertyClass
public class PetConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "pet/pet_global_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<Integer> MAX_PET_SLOTS = new ConfigProperty<>(CONFIG_FILE, "max-pet-slots");

    public static class Egg {
        public static final BehaviourItem ITEM = BehaviourItem.builder(
                        "pet_egg",
                        new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("egg.item"))
                                .builder()
                                .pdcKey(PetEggItemPDC.INSTANCE, true)
                                .build()
                )
                .onPlace(new PetEggPlaceHandler())
                .create(BehaviourItemRegistry.DEFAULT);

        public static final ConfigProperty<String> MODEL = new ConfigProperty<>(CONFIG_FILE, "egg.model");
        public static final ConfigProperty<Integer> HATCH_TIME = new ConfigProperty<>(CONFIG_FILE, "egg.hatch-time");

        public static class Hologram {
            public static final ConfigProperty<List<String>> HATCHING = new ConfigProperty<>(CONFIG_FILE, "egg.hologram.hatching");
            public static final ConfigProperty<List<String>> READY = new ConfigProperty<>(CONFIG_FILE, "egg.hologram.ready");
        }
    }
}
