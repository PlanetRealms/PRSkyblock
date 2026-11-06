package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.setttings.type.SettingView;
import org.jetbrains.annotations.NotNullByDefault;

/** Read-only planet setting access shared by local data and remote snapshots. */
@NotNullByDefault
public interface PlanetSettingsView {
    <T> SettingView<T> getSetting(PlanetSettingImpl setting);
}
