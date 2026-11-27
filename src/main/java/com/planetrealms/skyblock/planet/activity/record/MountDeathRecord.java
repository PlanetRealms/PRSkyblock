package com.planetrealms.skyblock.planet.activity.record;

import com.planetrealms.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@NotNullByDefault
public class MountDeathRecord {
    private EntityType entityType;
    private DamageCause damageCause;
    private int count;

    public boolean matches(EntityType entityType, DamageCause damageCause) {
        return this.entityType == entityType && this.damageCause == damageCause;
    }

    public void add(int amount) {
        this.count += amount;
    }

    public MountDeathRecord copy() {
        return new MountDeathRecord(entityType, damageCause, count);
    }
}
