package com.planetrealms.skyblock.player.home;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.PRSkyblock;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;

@Entity
@Data
@NoArgsConstructor
@NotNullByDefault
public class PlayerHome {
    private String name;
    private LocationData locationData;
    private Material icon = Material.RED_BED;

    public PlayerHome(String name, LocationData locationData) {
        this.name = name;
        this.locationData = locationData;
        this.icon = PRSkyblock.INSTANCE.getGUIConfigManager()
                .getOrThrow("home_icon_picker")
                .getItems().get("default").itemBuilder().builder().getMaterial();
    }
}
