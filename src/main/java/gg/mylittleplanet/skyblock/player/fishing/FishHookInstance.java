package gg.mylittleplanet.skyblock.player.fishing;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@Getter
@Setter
@RequiredArgsConstructor
public class FishHookInstance {
    private final @NotNull ItemStack rodItem;
    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;
    private boolean valid;
    private boolean pulled;
}
