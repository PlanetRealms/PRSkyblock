package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

@Setter
@Getter
public class SmeltAbilityContext extends PetSkinAbilityContext<SmeltAbility> {
    private final @NotNull SmeltAbility.Type type;
    private final @NotNull Collection<@NotNull ItemStack> originalDrops;
    private final @NotNull List<@NotNull ItemStack> processedDrops;

    public SmeltAbilityContext(@NotNull PlayerPetInstance petInstance,
                               @NotNull SmeltAbility.Type type,
                               @NotNull Collection<@NotNull ItemStack> originalDrops,
                               @NotNull List<@NotNull ItemStack> processedDrops) {
        super(
                SmeltAbility.class,
                ability -> ArrayUtils.contains(ability.getTypes(), type),
                petInstance
        );
        this.type = type;
        this.originalDrops = originalDrops;
        this.processedDrops = processedDrops;
    }
}
