package gg.mylittleplanet.skyblock.player.home;

import gg.mylittleplanet.commons.mongo.type.LocationData;
import gg.mylittleplanet.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Material;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerHome {
    private String name;
    private LocationData locationData;
    private Material iconMaterial;
}
