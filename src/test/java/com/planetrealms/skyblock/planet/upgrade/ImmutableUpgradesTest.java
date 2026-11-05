package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ImmutableUpgradesTest {

    @Test
    void missingUpgradesResolveToStartingLevelsWithoutMutatingStorage() throws ReflectiveOperationException {
        final PlanetUpgrades upgrades = new PlanetUpgrades("test");
        final PlanetData planet = planetWithUpgrades(upgrades);

        assertTrue(upgrades.getUpgradesMap().isEmpty());
        assertEquals(
                PlanetUpgrade.BANK_LIMIT.getStartingLevel(),
                planet.getUpgradeLevel(PlanetUpgrade.BANK_LIMIT)
        );

        final RemotePlanetData remote = RemotePlanetData.of(planet);
        assertEquals(
                PlanetUpgrade.BANK_LIMIT.getStartingLevel(),
                remote.getUpgradeLevel(PlanetUpgrade.BANK_LIMIT)
        );
        assertTrue(upgrades.getUpgradesMap().isEmpty());
        assertTrue(remote.getUpgrades().isEmpty());
        assertThrows(
                UnsupportedOperationException.class,
                () -> remote.getUpgrades().put(PlanetUpgrade.BANK_LIMIT, 5)
        );
    }

    @Test
    void remoteAndLocalUpgradeViewsAreDetachedFromStoredLevels() throws ReflectiveOperationException {
        final PlanetUpgrades upgrades = new PlanetUpgrades("test");

        // Simulate levels restored by persistence without involving the config-dependent
        // upgrade operation. Only this test accesses the underlying storage directly.
        final Map<PlanetUpgrade, Integer> stored = storedLevels(upgrades);
        stored.put(PlanetUpgrade.MEMBER_LIMIT, 2);

        final PlanetData planet = planetWithUpgrades(upgrades);
        final Map<PlanetUpgrade, Integer> localSnapshot = planet.getUpgradesMap();
        final RemotePlanetData remote = RemotePlanetData.of(planet);

        assertEquals(2, remote.getUpgradeLevel(PlanetUpgrade.MEMBER_LIMIT));
        assertEquals(2, localSnapshot.get(PlanetUpgrade.MEMBER_LIMIT));
        assertThrows(
                UnsupportedOperationException.class,
                () -> localSnapshot.put(PlanetUpgrade.MEMBER_LIMIT, 3)
        );
        assertThrows(
                UnsupportedOperationException.class,
                () -> remote.getUpgrades().put(PlanetUpgrade.MEMBER_LIMIT, 3)
        );

        stored.put(PlanetUpgrade.MEMBER_LIMIT, 3);

        assertEquals(3, planet.getUpgradeLevel(PlanetUpgrade.MEMBER_LIMIT));
        assertEquals(2, localSnapshot.get(PlanetUpgrade.MEMBER_LIMIT));
        assertEquals(2, remote.getUpgradeLevel(PlanetUpgrade.MEMBER_LIMIT));

        final RemotePlanetData refreshed = RemotePlanetData.of(planet);
        assertEquals(3, refreshed.getUpgradeLevel(PlanetUpgrade.MEMBER_LIMIT));
    }

    @SuppressWarnings("unchecked")
    private static Map<PlanetUpgrade, Integer> storedLevels(PlanetUpgrades upgrades)
            throws ReflectiveOperationException {
        final Field field = PlanetUpgrades.class.getDeclaredField("upgradesMap");
        field.setAccessible(true);
        return (Map<PlanetUpgrade, Integer>) field.get(upgrades);
    }

    private static PlanetData planetWithUpgrades(PlanetUpgrades upgrades)
            throws ReflectiveOperationException {
        // The no-arg persistence constructor avoids loading a planet config in a unit test.
        final PlanetData planet = new PlanetData();
        setField(planet, "planetId", UUID.randomUUID());
        setField(planet, "templateName", "test");
        setField(planet, "unlockedRegions", Set.of("start"));
        setField(planet, "upgrades", upgrades);
        return planet;
    }

    private static void setField(PlanetData planet, String name, Object value)
            throws ReflectiveOperationException {
        final Field field = PlanetData.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(planet, value);
    }
}
