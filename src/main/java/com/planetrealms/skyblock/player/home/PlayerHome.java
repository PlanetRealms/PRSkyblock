package com.planetrealms.skyblock.player.home;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.player.home.config.PlayerHomeConfig;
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
