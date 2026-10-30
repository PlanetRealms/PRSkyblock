package com.planetrealms.skyblock.player.home;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.PRSkyblock;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@Entity
@Data
@NoArgsConstructor
public class PlayerHome {
    private @NotNull String name;
    private @NotNull LocationData locationData;
    private @NotNull Material icon = Material.RED_BED;

    public PlayerHome(@NotNull String name, @NotNull LocationData locationData) {
        this.name = Objects.requireNonNull(name, "name");
        this.locationData = Objects.requireNonNull(locationData, "locationData");
        this.icon = PRSkyblock.INSTANCE.getGUIConfigManager()
                .getOrThrow("home_icon_picker")
                .getItems().get("default").itemBuilder().builder().getMaterial();
    }
}
