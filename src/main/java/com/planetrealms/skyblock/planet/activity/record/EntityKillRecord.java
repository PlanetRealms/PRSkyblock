package com.planetrealms.skyblock.planet.activity.record;

import com.planetrealms.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@NotNullByDefault
public class EntityKillRecord {
    private @Nullable EntityType entityType;
    private @Nullable Material weapon;
    private boolean bareHands;
    private int count;

    public boolean matches(@Nullable EntityType entityType, @Nullable Material weapon, boolean bareHands) {
        return this.entityType == entityType
                && this.weapon == weapon
                && this.bareHands == bareHands;
    }

    public boolean matchesQuery(@Nullable EntityType entity, @Nullable Material weapon, boolean bareHands) {
        if (bareHands) {
            return this.bareHands && (entity == null || this.entityType == entity);
        }
        if (weapon != null) {
            return this.weapon == weapon && (entity == null || this.entityType == entity);
        }
        if (entity != null) {
            return this.entityType == entity;
        }
        return true;
    }

    public void add(int amount) {
        this.count += amount;
    }

    public EntityKillRecord copy() {
        return new EntityKillRecord(entityType, weapon, bareHands, count);
    }
}
