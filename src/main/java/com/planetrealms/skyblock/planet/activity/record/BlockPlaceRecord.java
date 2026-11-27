package com.planetrealms.skyblock.planet.activity.record;

import com.planetrealms.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@NotNullByDefault
public class BlockPlaceRecord {
    private Material material;
    private @Nullable Integer x;
    private @Nullable Integer y;
    private @Nullable Integer z;
    private int count;

    public boolean matches(Material material, @Nullable Integer x, @Nullable Integer y, @Nullable Integer z) {
        return this.material == material
                && Objects.equals(this.x, x)
                && Objects.equals(this.y, y)
                && Objects.equals(this.z, z);
    }

    public boolean matchesQuery(@Nullable Material material,
                                @Nullable Collection<Material> materials,
                                @Nullable Integer x,
                                @Nullable Integer y,
                                @Nullable Integer z) {
        if (material != null && x != null && y != null && z != null) {
            return this.material == material
                    && Objects.equals(this.x, x)
                    && Objects.equals(this.y, y)
                    && Objects.equals(this.z, z);
        }
        if (material != null) {
            return this.material == material;
        }
        if (materials != null && !materials.isEmpty()) {
            return materials.contains(this.material);
        }
        return true;
    }

    public void add(int amount) {
        this.count += amount;
    }

    public BlockPlaceRecord copy() {
        return new BlockPlaceRecord(material, x, y, z, count);
    }
}
