package gg.mylittleplanet.skyblock.player.pet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggItemPDC;
import gg.mylittleplanet.skyblock.player.pet.egg.listener.PetEggPlaceHandler;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItem;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItemRegistry;

import java.io.File;
import java.util.List;

public class PetConfig extends ConfigPropertyClass {
    public static PetConfig INSTANCE;

    public static final ConfigProperty<Integer> MAX_PET_SLOTS = new ConfigProperty<>("max-pet-slots");

    public PetConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "pet/pet_global_config.yml")));
        INSTANCE = this;
    }

    public static class Egg {
        public static final ConfigProperty<BehaviourItem> ITEM = new ConfigProperty<>("egg.item", config ->
                BehaviourItem.builder(
                                "pet_egg",
                                new ConfigItemBuilder(config.getConfigurationSection("egg.item"))
                                        .builder()
                                        .pdcKey(PetEggItemPDC.INSTANCE, true)
                                        .build()
                        )
                        .onPlace(new PetEggPlaceHandler())
                        .create(BehaviourItemRegistry.DEFAULT)
        );

        public static final ConfigProperty<String> MODEL = new ConfigProperty<>("egg.model");
        public static final ConfigProperty<Integer> HATCH_TIME = new ConfigProperty<>("egg.hatch-time");

        public static class Hologram {
            public static final ConfigProperty<List<String>> HATCHING = new ConfigProperty<>("egg.hologram.hatching");
            public static final ConfigProperty<List<String>> READY = new ConfigProperty<>("egg.hologram.ready");
        }
    }
}
