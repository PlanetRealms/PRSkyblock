package com.planetrealms.skyblock.player.pet.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.pet.egg.PetEggItemPDC;
import com.planetrealms.skyblock.player.pet.egg.PetEggTier;
import com.planetrealms.skyblock.player.pet.egg.listener.PetEggPlaceHandler;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import com.planetrealms.toolkit.item.behaviour.BehaviourItem;
import com.planetrealms.toolkit.item.behaviour.BehaviourItemRegistry;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PetConfig extends ConfigPropertyClass {

    public PetConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "pet/pet_global_config.yml")));
    }

    public static class Egg {
        public static final ConfigProperty<Map<String, PetEggTier>> TIERS = new ConfigProperty<>("egg.tiers", config -> {
            final ConfigurationSection tiersSection = config.getConfigurationSection("egg.tiers");
            if (tiersSection == null)
                throw new IllegalStateException("No pet egg tiers configured");

            final Map<String, PetEggTier> tiers = new LinkedHashMap<>();
            for (String tierId : tiersSection.getKeys(false)) {
                final ConfigurationSection tierSection = Objects.requireNonNull(
                        tiersSection.getConfigurationSection(tierId),
                        "Missing pet egg tier configuration for " + tierId
                );
                final ConfigurationSection itemSection = Objects.requireNonNull(
                        tierSection.getConfigurationSection("item"),
                        "Missing item for pet egg tier " + tierId
                );
                final ConfigurationSection rewardsSection = Objects.requireNonNull(
                        tierSection.getConfigurationSection("rewards"),
                        "Missing rewards for pet egg tier " + tierId
                );
                final Map<String, Double> rewards = new LinkedHashMap<>();
                for (String rewardId : rewardsSection.getKeys(false))
                    rewards.put(rewardId, rewardsSection.getDouble(rewardId));

                tiers.put(tierId, new PetEggTier(
                        tierId,
                        Objects.requireNonNull(tierSection.getString("model"), "Missing model for pet egg tier " + tierId),
                        tierSection.getStringList("cracked-models"),
                        rewards,
                        BehaviourItem.builder(
                                        "pet_egg_" + tierId,
                                        new ConfigItemBuilder(itemSection)
                                                .builder()
                                                .pdcKey(PetEggItemPDC.INSTANCE, tierId)
                                                .build()
                                )
                                .onPlace(new PetEggPlaceHandler())
                                .create(BehaviourItemRegistry.DEFAULT)
                ));
            }
            if (tiers.isEmpty())
                throw new IllegalStateException("No pet egg tiers configured");
            return Collections.unmodifiableMap(tiers);
        });

        public static @NotNull PetEggTier getTier(@NotNull String tierId) {
            final PetEggTier tier = TIERS.get().get(tierId);
            if (tier == null)
                throw new IllegalArgumentException("Unknown pet egg tier: " + tierId);
            return tier;
        }

        public static final ConfigProperty<Integer> HATCH_TIME = new ConfigProperty<>("egg.hatch-time");

        public static class Hologram {
            public static final ConfigProperty<List<String>> HATCHING = new ConfigProperty<>("egg.hologram.hatching");
            public static final ConfigProperty<List<String>> READY = new ConfigProperty<>("egg.hologram.ready");
        }
    }
}
