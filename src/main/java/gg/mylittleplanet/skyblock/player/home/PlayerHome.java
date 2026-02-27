package gg.mylittleplanet.skyblock.player.home;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.skyblock.player.home.config.PlayerHomeConfig;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Entity
@Data
@NoArgsConstructor
@RequiredArgsConstructor
public class PlayerHome {
    private @NotNull String name;
    private @NotNull LocationData locationData;
    private @NotNull Material icon = PlayerHomeConfig.IconPickerGUI.ICONS.get().getFirst().builder().getMaterial();
}
