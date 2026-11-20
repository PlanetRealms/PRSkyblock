package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetRegionUnlockPointsRequirement;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One immutable region, its outgoing progression links and completion requirements.
 */
@NotNullByDefault
public record PlanetRegionConfig(
        String id,
        Component displayName,
        String guiConfig,
        PlanetBorder border,
        String memberBorderHologramText,
        String memberBorderHologramReadyText,
        String memberBorderHologramNoPointText,
        String visitorBorderHologramText,
        String entryDescription,
        boolean entryDescriptionFirstVisitOnly,
        @Unmodifiable Set<String> unlocksRegions,
        @Unmodifiable List<PlanetRegionRequirement> unlockRequirements,
        @Unmodifiable List<PlanetRegionRequirement> requirements,
        @Unmodifiable List<PlanetRegionRequirement> dailyChallenges,
        @Unmodifiable List<PlanetRegionRequirement> weeklyChallenges,
        int[] progressRequirements,
        float[] progressIntervals,
        @Unmodifiable List<String> actionsForInitiator,
        @Unmodifiable List<String> actionsForMembers,
        @Unmodifiable Set<Material> unlockedMaterials,
        @Unmodifiable Set<String> unlockedSpawners,
        @Unmodifiable Set<String> unlockedGenerators
) {

    public PlanetRegionConfig {
        if (!id.matches("[a-z0-9_-]{1,40}"))
            throw new IllegalArgumentException("Invalid region ID: " + id);
        if (PlainTextComponentSerializer.plainText().serialize(displayName).isBlank())
            throw new IllegalArgumentException("Empty display name for region " + id);
        if (entryDescription == null)
            throw new IllegalArgumentException("Null entry description in region " + id);
        if (guiConfig.isBlank())
            throw new IllegalArgumentException("Empty GUI config for region " + id);
        if (border.getCells().isEmpty())
            throw new IllegalArgumentException("Empty region: " + id);

        unlocksRegions = Set.copyOf(unlocksRegions);
        unlockRequirements = List.copyOf(unlockRequirements);
        requirements = List.copyOf(requirements);

        boolean pointsRequired = false;
        boolean balanceRequired = false;
        for (final PlanetRegionRequirement entry : unlockRequirements) {
            switch (entry.requirement()) {
                case RemotePlanetRegionUnlockPointsRequirement points -> {
                    if (pointsRequired || points.getAmount() < 0)
                        throw new IllegalArgumentException("Invalid unlock point requirement in " + id);
                    pointsRequired = true;
                }
                case RemotePlanetBankBalanceRequirement balance -> {
                    if (balanceRequired || balance.getBalance() < 0)
                        throw new IllegalArgumentException("Invalid bank balance requirement in " + id);
                    balanceRequired = true;
                }
                default -> throw new IllegalArgumentException(
                        "Unsupported region unlock requirement in " + id
                );
            }
        }
        dailyChallenges = List.copyOf(dailyChallenges);
        weeklyChallenges = List.copyOf(weeklyChallenges);
        actionsForInitiator = List.copyOf(actionsForInitiator);
        actionsForMembers = List.copyOf(actionsForMembers);
        unlockedMaterials = Set.copyOf(unlockedMaterials);
        unlockedSpawners = Set.copyOf(unlockedSpawners);
        unlockedGenerators = Set.copyOf(unlockedGenerators);
        progressRequirements = progressRequirements.clone();
        progressIntervals = progressIntervals.clone();

        for (final int index : progressRequirements) {
            if (index < 1 || index > requirements.size() + dailyChallenges.size() + weeklyChallenges.size())
                throw new IllegalArgumentException(
                        "Invalid progress requirement " + index + " in region " + id
                );
        }
        for (final float threshold : progressIntervals) {
            if (!Float.isFinite(threshold) || threshold < 0 || threshold > 100)
                throw new IllegalArgumentException(
                        "Invalid progress threshold " + threshold + " in region " + id);
        }
        validateConnected(id, border.getCells());
    }

    /**
     * Turn parsed coordinates into a region border and reject duplicate columns.
     * The adapter is responsible only for reading coordinate pairs from JSON.
     */
    static PlanetBorder borderFromColumns(String id, List<Long> columns) {
        final Set<Long> cells = new HashSet<>(columns);
        if (cells.isEmpty())
            throw new IllegalArgumentException("Empty region: " + id);
        if (cells.size() != columns.size())
            throw new IllegalArgumentException("Duplicate columns in region " + id);
        return PlanetBorder.fromCells(cells);
    }

    private static void validateConnected(String id, Set<Long> cells) {
        final Set<Long> visited = new HashSet<>();
        final ArrayDeque<Long> pending = new ArrayDeque<>();
        pending.add(cells.iterator().next());

        while (!pending.isEmpty()) {
            final long cell = pending.removeFirst();
            if (!visited.add(cell)) continue;
            final int x = PlanetBorder.x(cell);
            final int z = PlanetBorder.z(cell);

            for (final long neighbor : new long[]{
                    PlanetBorder.key(x + 1, z), PlanetBorder.key(x - 1, z),
                    PlanetBorder.key(x, z + 1), PlanetBorder.key(x, z - 1)
            }) {
                if (cells.contains(neighbor) && !visited.contains(neighbor))
                    pending.add(neighbor);
            }
        }

        if (visited.size() != cells.size())
            throw new IllegalArgumentException("Disconnected region columns: " + id);
    }
}
