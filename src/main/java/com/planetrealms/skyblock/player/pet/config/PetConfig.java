package com.planetrealms.skyblock.player.pet.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.pet.egg.PetEggItemPDC;
import com.planetrealms.skyblock.player.pet.egg.listener.PetEggPlaceHandler;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import com.planetrealms.toolkit.item.behaviour.BehaviourItem;
import com.planetrealms.toolkit.item.behaviour.BehaviourItemRegistry;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PetConfig extends ConfigPropertyClass {

    public PetConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "pet/pet_global_config.yml")));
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

        public static class Hologram {
            public static final ConfigProperty<List<String>> HATCHING = new ConfigProperty<>("egg.hologram.hatching");
            public static final ConfigProperty<List<String>> READY = new ConfigProperty<>("egg.hologram.ready");
        }
    }
}
