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
public class BlockBreakRecord {
    private Material material;
    private @Nullable String tool;
    private boolean silkTouch;
    private @Nullable String effect;
    private int count;

    public boolean matches(Material material, @Nullable String tool, boolean silkTouch, @Nullable String effect) {
        return this.material == material
                && this.silkTouch == silkTouch
                && Objects.equals(this.tool, tool)
                && Objects.equals(this.effect, effect);
    }

    public boolean matchesQuery(@Nullable Material material,
                                @Nullable Collection<Material> materials,
                                @Nullable String tool,
                                boolean silkTouch,
                                @Nullable String effect) {
        if (silkTouch) {
            return this.silkTouch && (material == null || this.material == material);
        }
        if (effect != null) {
            return effect.equalsIgnoreCase(this.effect) && (material == null || this.material == material);
        }
        if ("sword".equalsIgnoreCase(tool)) {
            return "sword".equalsIgnoreCase(this.tool) && (material == null || this.material == material);
        }
        if ("shears".equalsIgnoreCase(tool)) {
            return "shears".equalsIgnoreCase(this.tool);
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

    public BlockBreakRecord copy() {
        return new BlockBreakRecord(material, tool, silkTouch, effect, count);
    }
}
