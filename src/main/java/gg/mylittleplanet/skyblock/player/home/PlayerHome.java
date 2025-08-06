package gg.mylittleplanet.skyblock.player.home;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import lombok.*;
import org.bukkit.Material;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PlayerHome {
    private String name;
    private LocationData locationData;
    private Material iconMaterial;
}
