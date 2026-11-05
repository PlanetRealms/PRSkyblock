package com.planetrealms.skyblock.planet.member;

import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.setttings.type.SettingView;
import org.jetbrains.annotations.NotNullByDefault;

/** Read-only member permission settings for local and remote planet data. */
@NotNullByDefault
public interface PlanetMemberSettingsView {
    <T> SettingView<T> getSetting(PlanetMemberSettingImpl setting);
}
