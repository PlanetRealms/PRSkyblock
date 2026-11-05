package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.planet.member.PlanetMemberSettings;
import com.planetrealms.skyblock.planet.member.RemotePlanetMemberSettings;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class ImmutableSettingsTest {

    @Test
    void publicWarpSnapshotIsDetachedFromTheOwningPlanet() {
        final PlanetSettings local = new PlanetSettings(new HashMap<>());
        local.getSetting(PlanetSettingImpl.PUBLIC_WARP).setValue(true);

        final RemotePlanetSettings remote = RemotePlanetSettings.of(local);
        local.getSetting(PlanetSettingImpl.PUBLIC_WARP).setValue(false);

        final var setting = remote.getSetting(PlanetSettingImpl.PUBLIC_WARP);
        assertEquals(Boolean.TRUE, setting.getValue());
        assertEquals(Boolean.FALSE, setting.getNextValue());
        assertFalse(setting instanceof AbstractSetting<?>);
        assertThrows(
                UnsupportedOperationException.class,
                () -> remote.values().put(PlanetSettingImpl.PUBLIC_WARP, "false")
        );
    }

    @Test
    void enumSettingsKeepTheirValuesAndTransitions() {
        final PlanetSettings local = new PlanetSettings(new HashMap<>());
        local.getSetting(PlanetSettingImpl.PVP).setValue(PlanetPVPMode.EVERYONE);
        final RemotePlanetSettings remote = RemotePlanetSettings.of(local);

        assertEquals(
                PlanetPVPMode.EVERYONE,
                remote.getSetting(PlanetSettingImpl.PVP).getValue()
        );
        assertEquals("EVERYONE", remote.getSetting(PlanetSettingImpl.PVP).getStringRepresentation());
    }

    @Test
    void memberSettingsAreAlsoDetachedAndReadOnly() {
        final PlanetMemberSettings local = new PlanetMemberSettings(new HashMap<>());
        local.getSetting(PlanetMemberSettingImpl.INVITE_MEMBERS).setValue(true);
        final RemotePlanetMemberSettings remote = RemotePlanetMemberSettings.of(local);

        local.getSetting(PlanetMemberSettingImpl.INVITE_MEMBERS).setValue(false);

        assertEquals(
                Boolean.TRUE,
                remote.getSetting(PlanetMemberSettingImpl.INVITE_MEMBERS).getValue()
        );
        assertThrows(
                UnsupportedOperationException.class,
                () -> remote.values().put(PlanetMemberSettingImpl.INVITE_MEMBERS, "false")
        );
    }
}
