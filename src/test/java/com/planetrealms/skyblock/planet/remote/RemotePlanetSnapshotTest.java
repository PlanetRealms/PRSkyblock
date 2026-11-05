package com.planetrealms.skyblock.planet.remote;

import com.google.gson.Gson;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.skyblock.planet.member.PlanetMemberSettings;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.remote.points.RemotePlanetPointSource;
import com.planetrealms.skyblock.planet.remote.points.RemotePlanetPointStats;
import com.planetrealms.skyblock.planet.remote.points.RemotePlanetPoints;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RemotePlanetSnapshotTest {
    @Test
    void settingsAreDetachedAndReadOnly() {
        final PlanetSettings live = new PlanetSettings(new HashMap<>());
        live.<Boolean>getSetting(PlanetSettingImpl.PUBLIC_WARP).setValue(true);

        final RemotePlanetSettings publicSnapshot = RemotePlanetSettings.of(live);
        live.<Boolean>getSetting(PlanetSettingImpl.PUBLIC_WARP).setValue(false);

        assertEquals(true, publicSnapshot.getValue(PlanetSettingImpl.PUBLIC_WARP));
        assertEquals("false", publicSnapshot.getNextValueString(PlanetSettingImpl.PUBLIC_WARP));
        assertEquals(false, RemotePlanetSettings.of(live).getValue(PlanetSettingImpl.PUBLIC_WARP));
        assertThrows(UnsupportedOperationException.class, () ->
                publicSnapshot.values().put(PlanetSettingImpl.PUBLIC_WARP, "false")
        );

        final RemotePlanetSettings defaults = new RemotePlanetSettings(Map.of());
        assertEquals(false, defaults.getValue(PlanetSettingImpl.PUBLIC_WARP));
        assertEquals(PlanetPVPMode.DISABLED, defaults.getValue(PlanetSettingImpl.PVP));
        assertEquals(PlanetPVPMode.DISABLED.toString(), defaults.getValueString(PlanetSettingImpl.PVP));
    }

    @Test
    void memberPermissionsAreDetached() {
        final PlanetMemberSettings live = new PlanetMemberSettings(new HashMap<>());
        live.<Boolean>getSetting(PlanetMemberSettingImpl.MANAGE_PERMISSIONS).setValue(true);

        final RemotePlanetMemberSettings snapshot = RemotePlanetMemberSettings.of(live);
        live.<Boolean>getSetting(PlanetMemberSettingImpl.MANAGE_PERMISSIONS).setValue(false);

        assertTrue(snapshot.getValue(PlanetMemberSettingImpl.MANAGE_PERMISSIONS));
        assertFalse(RemotePlanetMemberSettings.of(live).getValue(PlanetMemberSettingImpl.MANAGE_PERMISSIONS));
        assertFalse(snapshot.getValue(PlanetMemberSettingImpl.OPEN_CHEST));
        assertThrows(UnsupportedOperationException.class, () ->
                snapshot.values().put(PlanetMemberSettingImpl.MANAGE_PERMISSIONS, false)
        );
    }

    @Test
    void pointsAndBoostersAreDetached() {
        final PlanetPoints live = new PlanetPoints();
        live.addBonusPoints(10);
        final RemotePlanetPoints points = RemotePlanetPoints.of(live);
        live.addBonusPoints(5);

        assertEquals(10, points.getTotalPoints());
        assertEquals(0, points.getSource(PlanetPointsSourceType.BLOCKS_BROKEN).getTotalPoints());
        assertTrue(points.sources().isEmpty());
        assertThrows(UnsupportedOperationException.class, () ->
                points.sources().put(
                        PlanetPointsSourceType.BLOCKS_BROKEN,
                        RemotePlanetPointSource.EMPTY
                )
        );

        final ProtocolBooster booster = new ProtocolBooster(
                UUID.randomUUID(),
                BoosterType.SELL,
                1.5f,
                10,
                20
        );
        final RemoteBooster immutableBooster = RemoteBooster.of(booster);
        booster.setMultiplier(3.0f);
        assertEquals(1.5f, immutableBooster.multiplier());
    }

    @Test
    void collectionCopiesRemainImmutableAfterGsonRoundTrip() {
        final UUID id = UUID.randomUUID();
        final Map<UUID, RemotePlanetMember> members = new HashMap<>();
        members.put(id, new RemotePlanetMember(10, new RemotePlanetMemberSettings(Map.of(
                PlanetMemberSettingImpl.OPEN_CHEST,
                true
        ))));

        final Set<String> regions = new HashSet<>(Set.of("spawn"));
        final Map<String, Float> contributions = new HashMap<>(Map.of(id.toString(), 12.5f));
        final RemotePlanetPointStats stats = new RemotePlanetPointStats(12.5f, 1, contributions);
        final Map<String, RemotePlanetPointStats> statsMap = new HashMap<>(Map.of("STONE", stats));
        final RemotePlanetPointSource source = new RemotePlanetPointSource(12.5, 1, statsMap);
        final RemotePlanetPoints points = new RemotePlanetPoints(12.5f, 0, Map.of(
                PlanetPointsSourceType.BLOCKS_BROKEN,
                source
        ));

        final RemotePlanetData snapshot = new RemotePlanetData(
                "default",
                UUID.randomUUID(),
                members,
                42,
                Map.of(),
                regions,
                points,
                Set.of(new RemoteBooster(UUID.randomUUID(), BoosterType.SELL, 1.5f, 1, 100)),
                Map.of(1, new RemoteSeasonalPlanetData(points)),
                0,
                0,
                new RemotePlanetSettings(Map.of(PlanetSettingImpl.PUBLIC_WARP, "true")),
                0,
                Set.of(id),
                Set.of()
        );

        regions.add("new");
        members.clear();
        contributions.clear();
        statsMap.clear();

        assertEquals(Set.of("spawn"), snapshot.getUnlockedRegions());
        assertEquals(1, snapshot.getMembers().size());
        assertEquals(1, snapshot.getPoints().getSource(PlanetPointsSourceType.BLOCKS_BROKEN).getStatsMap().size());
        assertEquals(12.5f, snapshot.getPoints().getSource(PlanetPointsSourceType.BLOCKS_BROKEN)
                .getStatForKey("STONE").getPointsFromSources().get(id.toString()));

        final Gson gson = new Gson();
        final RemotePlanetData decoded = gson.fromJson(gson.toJson(snapshot), RemotePlanetData.class);
        assertEquals(snapshot.getSettings(), decoded.getSettings());
        assertEquals(snapshot.getMembers(), decoded.getMembers());
        assertEquals(snapshot.getPoints(), decoded.getPoints());
        assertEquals(snapshot.getBoosters(), decoded.getBoosters());

        assertThrows(UnsupportedOperationException.class, () -> decoded.getMembers().clear());
        assertThrows(UnsupportedOperationException.class, () -> decoded.getUnlockedRegions().add("new"));
        assertThrows(UnsupportedOperationException.class, () ->
                decoded.getSettings().values().put(PlanetSettingImpl.PUBLIC_WARP, "false")
        );
        assertThrows(UnsupportedOperationException.class, () ->
                decoded.getMembers().get(id).settings().values().put(PlanetMemberSettingImpl.OPEN_CHEST, false)
        );
        assertThrows(UnsupportedOperationException.class, () ->
                decoded.getPoints().sources().clear()
        );
        assertThrows(UnsupportedOperationException.class, () ->
                decoded.getPoints().getSource(PlanetPointsSourceType.BLOCKS_BROKEN)
                        .getStatForKey("STONE").pointsFromSources().clear()
        );
        assertThrows(UnsupportedOperationException.class, () ->
                decoded.getSeasonalData().clear()
        );
    }
}
