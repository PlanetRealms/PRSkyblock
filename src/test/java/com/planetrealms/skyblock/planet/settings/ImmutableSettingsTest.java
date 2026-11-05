package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.planet.member.PlanetMemberSettings;
import com.planetrealms.skyblock.planet.member.RemotePlanetMemberSettings;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangeMemberSettingRequest;
import com.planetrealms.skyblock.setttings.impl.EnumSettings;
import com.planetrealms.skyblock.setttings.impl.BooleanSettings;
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
    void settingRequestsCarryTextAndParseTheDeclaredType() {
        final PlanetPlayerChangeMemberSettingRequest request =
                new PlanetPlayerChangeMemberSettingRequest(
                        java.util.UUID.randomUUID(),
                        java.util.UUID.randomUUID(),
                        java.util.UUID.randomUUID(),
                        PlanetMemberSettingImpl.INVITE_MEMBERS,
                        "true"
                );

        assertEquals("true", request.getValueString());

        final var localBoolean = new BooleanSettings(false);
        assertEquals(Boolean.TRUE, localBoolean.parseValue(request.getValueString()));
        assertEquals(Boolean.FALSE, localBoolean.parseValue("false"));
        assertThrows(IllegalArgumentException.class, () -> localBoolean.parseValue("enabled"));

        final var localEnum = new EnumSettings<>(PlanetPVPMode.DISABLED, PlanetPVPMode.class);
        final PlanetPVPMode typedEnum = localEnum.parseValue(PlanetPVPMode.EVERYONE.toString());
        assertEquals(PlanetPVPMode.EVERYONE, typedEnum);
        assertThrows(IllegalArgumentException.class, () -> localEnum.parseValue("INVALID"));
    }

    @Test
    void snapshottingMissingDefaultsDoesNotMutateTheStoredSettings() {
        final PlanetSettings local = new PlanetSettings(new HashMap<>());
        final RemotePlanetSettings remote = RemotePlanetSettings.of(local);

        assertTrue(local.snapshotValues().isEmpty());
        assertEquals(
                Boolean.FALSE,
                remote.getSetting(PlanetSettingImpl.PUBLIC_WARP).getValue()
        );
        assertTrue(local.snapshotValues().isEmpty());

        final PlanetMemberSettings member = new PlanetMemberSettings(new HashMap<>());
        final RemotePlanetMemberSettings memberRemote = RemotePlanetMemberSettings.of(member);
        assertTrue(member.snapshotValues().isEmpty());
        assertEquals(
                Boolean.FALSE,
                memberRemote.getSetting(PlanetMemberSettingImpl.MANAGE_PERMISSIONS).getValue()
        );
        assertTrue(member.snapshotValues().isEmpty());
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
