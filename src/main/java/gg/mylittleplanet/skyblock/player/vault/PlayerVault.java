package gg.mylittleplanet.skyblock.player.vault;

import gg.mylittleplanet.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

// FIXME needs custom codec
@Entity
@Data
@AllArgsConstructor
public class PlayerVault {
    private HashMap<Integer, ItemStack[]> vaultsContents;
}
