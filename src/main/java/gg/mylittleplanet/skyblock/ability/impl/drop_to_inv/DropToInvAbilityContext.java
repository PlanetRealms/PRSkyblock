package gg.mylittleplanet.skyblock.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.ability.PlayerAbilityContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

@Setter
@Getter
public class DropToInvAbilityContext extends PlayerAbilityContext<DropToInvAbility> {
    private final @NotNull DropToInvAbility.Type type;
    private final @NotNull Location dropLocation;
    private final @NotNull Collection<@NotNull ItemStack> itemsToDrop;

    public DropToInvAbilityContext(@NotNull MLPPlayer player,
                                   @NotNull DropToInvAbility.Type type,
                                   @NotNull Location dropLocation,
                                   @NotNull Collection<@NotNull ItemStack> itemsToDrop) {
        super(DropToInvAbility.class, player);
        this.type = type;
        this.dropLocation = dropLocation;
        this.itemsToDrop = itemsToDrop;
    }
}
