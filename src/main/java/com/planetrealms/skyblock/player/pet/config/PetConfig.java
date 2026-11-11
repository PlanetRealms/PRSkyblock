package com.planetrealms.skyblock.player.pet.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.pet.egg.PetEggItemPDC;
import com.planetrealms.skyblock.player.pet.egg.PetEggTier;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import com.planetrealms.toolkit.item.behaviour.BehaviourItem;
import com.planetrealms.toolkit.item.behaviour.BehaviourItemRegistry;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@NotNullByDefault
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
                final ConfigurationSection tierSection = tiersSection.getConfigurationSection(tierId);
                final ConfigurationSection itemSection = tierSection.getConfigurationSection("item");
                final ConfigurationSection rewardsSection = tierSection.getConfigurationSection("rewards");
                final List<Integer> chanceRange = tierSection.getIntegerList("chance-range");
                final int minChance = chanceRange.isEmpty() ? 1 : chanceRange.getFirst();
                final int maxChance = chanceRange.isEmpty() ? 100 : chanceRange.getLast();
                if ((!chanceRange.isEmpty() && chanceRange.size() != 2)
                        || minChance < 1 || maxChance > 100 || minChance > maxChance)
                    throw new IllegalArgumentException("Invalid pet egg chance range for tier: " + tierId);

                final Map<String, Double> rewards = new LinkedHashMap<>();
                for (String rewardId : rewardsSection.getKeys(false))
                    rewards.put(rewardId, rewardsSection.getDouble(rewardId));

                tiers.put(tierId, new PetEggTier(
                        tierId,
                        rewards,
                        tierSection.getLong("hatch-time"),
                        minChance,
                        maxChance,
                        BehaviourItem.builder(
                                        "pet_egg_" + tierId,
                                        new ConfigItemBuilder(itemSection)
                                                .builder()
                                                .pdcKey(PetEggItemPDC.INSTANCE, tierId)
                                                .build()
                                )
                                .create(BehaviourItemRegistry.DEFAULT)
                ));
            }
            return Map.copyOf(tiers);
        });

        public static PetEggTier getTier(String tierId) {
            final PetEggTier tier = TIERS.get().get(tierId);
            if (tier == null)
                throw new IllegalArgumentException("Unknown pet egg tier: " + tierId);
            return tier;
        }

    }
}
