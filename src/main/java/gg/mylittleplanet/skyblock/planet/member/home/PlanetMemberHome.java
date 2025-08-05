package gg.mylittleplanet.skyblock.planet.member.home;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import lombok.Data;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Data
public class PlanetMemberHome {
    private @NotNull String name;
    private @NotNull LocationData locationData;
    private @NotNull Material iconMaterial;
}
