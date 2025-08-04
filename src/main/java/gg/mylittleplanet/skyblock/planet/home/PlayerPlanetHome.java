package gg.mylittleplanet.skyblock.planet.home;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import lombok.Data;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Data
public class PlayerPlanetHome {
    private @NotNull String name;
    private @NotNull LocationData locationData;
    private @NotNull Material iconMaterial;
}
