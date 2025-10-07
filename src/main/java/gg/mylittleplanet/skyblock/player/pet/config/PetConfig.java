package gg.mylittleplanet.skyblock.player.pet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggItemPDC;
import gg.mylittleplanet.skyblock.player.pet.egg.listener.PetEggPlaceHandler;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItem;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItemRegistry;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PetConfig extends ConfigPropertyClass {

    public PetConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "pet/pet_global_config.yml")));
        Egg.ITEM.get(); // need to get it at least once to register the item!
    }

    public static final ConfigProperty<Integer> MAX_PET_SLOTS = new ConfigProperty<>("max-pet-slots");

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

        public static final ConfigProperty<Map<String, List<String>>> MODELS = new ConfigProperty<Map<String, List<String>>>("egg.models", config -> {
            final var section = config.getConfigurationSection("egg.models");
            if (section == null)
                throw new IllegalStateException("No pet egg models configured");

            return section.getKeys(false).stream()
                    .collect(Collectors.toMap(
                            key -> key,
                            section::getStringList
                    ));
        });

        public static final ConfigProperty<Integer> HATCH_TIME = new ConfigProperty<>("egg.hatch-time");
        public static final ConfigProperty<List<Integer>> CRACK_TIMES = new ConfigProperty<>("egg.crack-times");

        public static class Hologram {
            public static final ConfigProperty<List<String>> HATCHING = new ConfigProperty<>("egg.hologram.hatching");
            public static final ConfigProperty<List<String>> READY = new ConfigProperty<>("egg.hologram.ready");
        }
    }
}
