package gg.mylittleplanet.skyblock.player.vault;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.player.vault.config.PlayerVaultConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerVault {
    public static final int SIZE = 54;
    
    private HashMap<Integer, ItemStack> contents = new HashMap<>();
    private Material icon = PlayerVaultConfig.IconPickerGUI.ICONS.get().getFirst().builder().getMaterial();
}
