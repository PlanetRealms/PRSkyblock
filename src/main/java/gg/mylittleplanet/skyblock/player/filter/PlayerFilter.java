package gg.mylittleplanet.skyblock.player.filter;

import lombok.Data;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Data
public class PlayerFilter {

    private @NotNull List<Material> filteredMaterials;
}
