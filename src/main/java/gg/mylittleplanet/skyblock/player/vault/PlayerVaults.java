package gg.mylittleplanet.skyblock.player.vault;

import gg.mylittleplanet.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerVaults {
    private HashMap<Integer, ArrayList<ItemStack>> vaultsContents;
}
