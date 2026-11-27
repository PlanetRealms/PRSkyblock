package com.planetrealms.skyblock.planet.activity.tracker;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.activity.record.BlockBreakRecord;
import com.planetrealms.skyblock.planet.activity.record.BlockPlaceRecord;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.bukkit.Location;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@NotNullByDefault
public class BlockActivityTracker {
    private final List<BlockBreakRecord> breaks = new ArrayList<>();
    private final List<BlockPlaceRecord> places = new ArrayList<>();

    public BlockActivityTracker(BlockActivityTracker other) {
        for (BlockBreakRecord r : other.breaks) {
            this.breaks.add(r.copy());
        }
        for (BlockPlaceRecord r : other.places) {
            this.places.add(r.copy());
        }
    }

    public BlockActivityTracker copy() {
        return new BlockActivityTracker(this);
    }

    public void recordBreak(Material material, @Nullable String tool, boolean silkTouch, @Nullable String effect, int amount) {
        if (amount <= 0) return;
        for (BlockBreakRecord r : breaks) {
            if (r.matches(material, tool, silkTouch, effect)) {
                r.add(amount);
                return;
            }
        }
        breaks.add(new BlockBreakRecord(material, tool, silkTouch, effect, amount));
    }

    public void recordPlace(Material material, @Nullable Location location, int amount) {
        if (amount <= 0) return;
        final Integer x = location != null ? location.getBlockX() : null;
        final Integer y = location != null ? location.getBlockY() : null;
        final Integer z = location != null ? location.getBlockZ() : null;

        for (BlockPlaceRecord r : places) {
            if (r.matches(material, x, y, z)) {
                r.add(amount);
                return;
            }
        }
        places.add(new BlockPlaceRecord(material, x, y, z, amount));
    }

    public int getBlockBreaks(@Nullable Material material,
                              @Nullable Collection<Material> materials,
                              @Nullable String tool,
                              boolean silkTouch,
                              @Nullable String effect) {
        return breaks.stream()
                .filter(r -> r.matchesQuery(material, materials, tool, silkTouch, effect))
                .mapToInt(BlockBreakRecord::getCount)
                .sum();
    }

    public int getBlockPlaces(@Nullable Material material,
                              @Nullable Collection<Material> materials,
                              @Nullable Integer x,
                              @Nullable Integer y,
                              @Nullable Integer z) {
        return places.stream()
                .filter(r -> r.matchesQuery(material, materials, x, y, z))
                .mapToInt(BlockPlaceRecord::getCount)
                .sum();
    }
}
