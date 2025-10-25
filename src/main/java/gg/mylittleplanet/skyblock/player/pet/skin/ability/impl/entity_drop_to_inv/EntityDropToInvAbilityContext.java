package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Setter
@Getter
public class EntityDropToInvAbilityContext extends PetSkinAbilityContext<EntityDropToInvAbility> {
    private final @NotNull Entity killedEntity;
    private final @NotNull List<@NotNull ItemStack> itemsToDrop;

    public EntityDropToInvAbilityContext(@NotNull PlayerPetInstance petInstance,
                                         @NotNull Entity killedEntity,
                                         @NotNull List<@NotNull ItemStack> itemsToDrop) {
        super(EntityDropToInvAbility.class, petInstance);
        this.killedEntity = killedEntity;
        this.itemsToDrop = itemsToDrop;
    }
}
