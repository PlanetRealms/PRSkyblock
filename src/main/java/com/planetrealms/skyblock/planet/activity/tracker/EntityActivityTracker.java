package com.planetrealms.skyblock.planet.activity.tracker;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.activity.record.BucketEntityRecord;
import com.planetrealms.skyblock.planet.activity.record.EntityKillRecord;
import com.planetrealms.skyblock.planet.activity.record.MountDeathRecord;
import com.planetrealms.skyblock.planet.activity.record.ShearRecord;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@Entity
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@NotNullByDefault
public class EntityActivityTracker {
    private final List<EntityKillRecord> kills = new ArrayList<>();
    private final List<ShearRecord> shears = new ArrayList<>();
    private final List<BucketEntityRecord> buckets = new ArrayList<>();
    private final List<MountDeathRecord> mountDeaths = new ArrayList<>();
    private final Map<EntityType, Integer> breeds = new EnumMap<>(EntityType.class);
    private final Map<EntityType, Integer> builds = new EnumMap<>(EntityType.class);

    public EntityActivityTracker(EntityActivityTracker other) {
        for (EntityKillRecord r : other.kills) {
            this.kills.add(r.copy());
        }
        for (ShearRecord r : other.shears) {
            this.shears.add(r.copy());
        }
        for (BucketEntityRecord r : other.buckets) {
            this.buckets.add(r.copy());
        }
        for (MountDeathRecord r : other.mountDeaths) {
            this.mountDeaths.add(r.copy());
        }
        this.breeds.putAll(other.breeds);
        this.builds.putAll(other.builds);
    }

    public EntityActivityTracker copy() {
        return new EntityActivityTracker(this);
    }

    public void recordKill(@Nullable EntityType entityType, @Nullable Material weapon, boolean bareHands, int amount) {
        if (amount <= 0) return;
        for (EntityKillRecord r : kills) {
            if (r.matches(entityType, weapon, bareHands)) {
                r.add(amount);
                return;
            }
        }
        kills.add(new EntityKillRecord(entityType, weapon, bareHands, amount));
    }

    public void recordShear(EntityType entityType, @Nullable String variant, int amount) {
        if (amount <= 0) return;
        for (ShearRecord r : shears) {
            if (r.matches(entityType, variant)) {
                r.add(amount);
                return;
            }
        }
        shears.add(new ShearRecord(entityType, variant, amount));
    }

    public void recordBucket(EntityType entityType, @Nullable String variant, int amount) {
        if (amount <= 0) return;
        for (BucketEntityRecord r : buckets) {
            if (r.matches(entityType, variant)) {
                r.add(amount);
                return;
            }
        }
        buckets.add(new BucketEntityRecord(entityType, variant, amount));
    }

    public void recordMountDeath(EntityType entityType, DamageCause damageCause, int amount) {
        if (amount <= 0) return;
        for (MountDeathRecord r : mountDeaths) {
            if (r.matches(entityType, damageCause)) {
                r.add(amount);
                return;
            }
        }
        mountDeaths.add(new MountDeathRecord(entityType, damageCause, amount));
    }

    public void recordBreed(EntityType entityType, int amount) {
        if (amount <= 0) return;
        breeds.merge(entityType, amount, Integer::sum);
    }

    public void recordBuild(EntityType entityType, int amount) {
        if (amount <= 0) return;
        builds.merge(entityType, amount, Integer::sum);
    }

    public int getKills(@Nullable EntityType entity, @Nullable Material weapon, boolean bareHands) {
        return kills.stream()
                .filter(r -> r.matchesQuery(entity, weapon, bareHands))
                .mapToInt(EntityKillRecord::getCount)
                .sum();
    }

    public int getShears(EntityType entity, @Nullable String variant) {
        return shears.stream()
                .filter(r -> r.matchesQuery(entity, variant))
                .mapToInt(ShearRecord::getCount)
                .sum();
    }

    public int getBucketEntities(EntityType entity, boolean distinctVariants) {
        if (distinctVariants) {
            return (int) buckets.stream()
                    .filter(r -> r.getEntityType() == entity && r.getVariant() != null)
                    .map(BucketEntityRecord::getVariant)
                    .distinct()
                    .count();
        }
        return buckets.stream()
                .filter(r -> r.getEntityType() == entity)
                .mapToInt(BucketEntityRecord::getCount)
                .sum();
    }

    public int getMountDeaths(EntityType entity, DamageCause cause) {
        return mountDeaths.stream()
                .filter(r -> r.matches(entity, cause))
                .mapToInt(MountDeathRecord::getCount)
                .sum();
    }

    public int getBreeds(@Nullable EntityType entity) {
        if (entity != null) {
            return breeds.getOrDefault(entity, 0);
        }
        return breeds.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getEntityBuilds(EntityType entity) {
        return builds.getOrDefault(entity, 0);
    }
}
