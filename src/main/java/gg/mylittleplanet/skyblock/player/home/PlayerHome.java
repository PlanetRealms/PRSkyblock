package gg.mylittleplanet.skyblock.player.home;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bukkit.Material;

@Entity
@Data
@NoArgsConstructor
public class PlayerHome {
    private String name;
    private LocationData locationData;
    private Material icon = PlayerHomeConfig.IconPickerGUI.ICONS.get().getFirst().builder().getMaterial();

    public PlayerHome(String name, LocationData locationData) {
        this.name = name;
        this.locationData = locationData;
    }
}
