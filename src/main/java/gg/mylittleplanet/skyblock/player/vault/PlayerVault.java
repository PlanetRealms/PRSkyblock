package gg.mylittleplanet.skyblock.player.vault;

import gg.mylittleplanet.morphia.annotations.Entity;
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
    private HashMap<Integer, ItemStack> contents = new HashMap<>();
    // FIXME add default to config
    private Material iconMaterial = Material.ENDER_CHEST;
}
