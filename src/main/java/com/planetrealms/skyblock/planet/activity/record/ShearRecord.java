package com.planetrealms.skyblock.planet.activity.record;

import com.planetrealms.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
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
public class ShearRecord {
    private EntityType entityType;
    private @Nullable String variant;
    private int count;

    public boolean matches(EntityType entityType, @Nullable String variant) {
        return this.entityType == entityType && Objects.equals(this.variant, variant);
    }

    public boolean matchesQuery(EntityType entity, @Nullable String variant) {
        if (this.entityType != entity) return false;
        if (variant != null) {
            return variant.equalsIgnoreCase(this.variant);
        }
        return true;
    }

    public void add(int amount) {
        this.count += amount;
    }

    public ShearRecord copy() {
        return new ShearRecord(entityType, variant, count);
    }
}
