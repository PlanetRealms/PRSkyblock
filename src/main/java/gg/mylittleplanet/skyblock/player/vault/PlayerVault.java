package gg.mylittleplanet.skyblock.player.vault;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.player.vault.config.PlayerVaultConfig;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlayerVault {
    public static final int SIZE = 54;
    
    private @NotNull HashMap<Integer, ItemStack> contents = new HashMap<>();
    private @NotNull Material icon = PlayerVaultConfig.IconPickerGUI.ICONS.get().getFirst().builder().getMaterial();
}
