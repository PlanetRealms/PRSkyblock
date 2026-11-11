package com.planetrealms.skyblock.player.pet.egg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.pet.config.PetImplConfig;
import com.planetrealms.skyblock.player.pet.config.PetImplTypeConfig;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.item.behaviour.BehaviourItem;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public record PetEggTier(
        String id,
        Map<String, Double> rewards,
        long hatchTime,
        int minChance,
        int maxChance,
        BehaviourItem item
) {
    public String displayName() {
        return Character.toUpperCase(this.id.charAt(0)) + this.id.substring(1);
    }

    public int rollChance() {
        return ThreadLocalRandom.current().nextInt(this.minChance, this.maxChance + 1);
    }

    public ItemStack getItemStack(int amount, int chance) {
        return new ItemBuilder(this.item.getItemStack(amount))
                .pdcKey(PetEggChancePDC.INSTANCE, chance)
                .appendLoreLine(ColorUtils.color("<gray>Hatch success chance: <green>" + chance + "%"))
                .build();
    }

    public PetImplTypeConfig rollPetType() {
        final String rewardId = PetEggRewardSelector.choose(this.rewards);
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
