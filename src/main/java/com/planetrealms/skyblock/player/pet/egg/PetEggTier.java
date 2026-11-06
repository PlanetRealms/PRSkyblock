package com.planetrealms.skyblock.player.pet.egg;

import com.planetrealms.skyblock.player.pet.config.PetImplConfig;
import com.planetrealms.skyblock.player.pet.config.PetImplTypeConfig;
import com.planetrealms.toolkit.item.behaviour.BehaviourItem;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public record PetEggTier(
        @NotNull String id,
        @NotNull String modelId,
        @NotNull List<String> crackedModels,
        @NotNull Map<String, Double> rewards,
        @NotNull BehaviourItem item
) {
    public PetEggTier {
        if (Objects.requireNonNull(id).isBlank() || Objects.requireNonNull(modelId).isBlank())
            throw new IllegalArgumentException("Pet egg tier and model must not be blank");

        crackedModels = List.copyOf(crackedModels);
        if (crackedModels.isEmpty() || crackedModels.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("Pet egg tier " + id + " must define cracked models");

        rewards = Collections.unmodifiableMap(new LinkedHashMap<>(rewards));
        PetEggRewardSelector.validate(rewards);
        Objects.requireNonNull(item);
    }

    public @NotNull PetImplTypeConfig rollPetType() {
        final String rewardId = PetEggRewardSelector.choose(
                this.rewards,
                ThreadLocalRandom.current().nextDouble()
        );
        final String[] parts = rewardId.split("/", 2);
        final PetImplConfig impl = INSTANCE.getPetImplConfigManager().get(parts[0]);
        if (impl == null)
            throw new IllegalStateException("Unknown pet impl configured for egg " + this.id + ": " + parts[0]);

        final PetImplTypeConfig type = impl.types().get(parts[1]);
        if (type == null)
            throw new IllegalStateException("Unknown pet type configured for egg " + this.id + ": " + rewardId);
        return type;
    }
}
