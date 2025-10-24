package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.block_drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Setter
@Getter
public class BlockDropToInvAbilityContext extends PetSkinAbilityContext<BlockDropToInvAbility> {
    private final @NotNull BlockBreakEvent bukkitEvent;
    private final @NotNull List<@NotNull ItemStack> itemsToDrop;

    public BlockDropToInvAbilityContext(@NotNull PlayerPetInstance petInstance,
                                        @NotNull BlockBreakEvent bukkitEvent,
                                        @NotNull List<@NotNull ItemStack> itemsToDrop) {
        super(BlockDropToInvAbility.class, petInstance);
        this.bukkitEvent = bukkitEvent;
        this.itemsToDrop = itemsToDrop;
    }
}
