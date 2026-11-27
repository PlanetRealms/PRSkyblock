package com.planetrealms.skyblock.planet.activity.tracker;

import com.planetrealms.morphia.annotations.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

@Entity
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@NotNullByDefault
public class ItemActivityTracker {
    private final Map<Material, Integer> crafted = new EnumMap<>(Material.class);
    private final Map<Material, Integer> consumed = new EnumMap<>(Material.class);
    private final Map<Material, Integer> broken = new EnumMap<>(Material.class);
    private final Map<Material, Integer> tradeSpent = new EnumMap<>(Material.class);
    private final Map<Material, Integer> fishCaught = new EnumMap<>(Material.class);
    private int waterFishCaught;

    public ItemActivityTracker(ItemActivityTracker other) {
        this.crafted.putAll(other.crafted);
        this.consumed.putAll(other.consumed);
        this.broken.putAll(other.broken);
        this.tradeSpent.putAll(other.tradeSpent);
        this.fishCaught.putAll(other.fishCaught);
        this.waterFishCaught = other.waterFishCaught;
    }

    public ItemActivityTracker copy() {
        return new ItemActivityTracker(this);
    }

    public void recordCraft(Material material, int amount) {
        if (amount <= 0) return;
        crafted.merge(material, amount, Integer::sum);
    }

    public void recordConsume(Material material, int amount) {
        if (amount <= 0) return;
        consumed.merge(material, amount, Integer::sum);
    }

    public void recordBreak(Material material, int amount) {
        if (amount <= 0) return;
        broken.merge(material, amount, Integer::sum);
    }

    public void recordTradeSpend(Material currency, int amount) {
        if (amount <= 0) return;
        tradeSpent.merge(currency, amount, Integer::sum);
    }

    public void recordFishCatch(@Nullable Material caughtMaterial, boolean waterCatch, int amount) {
        if (amount <= 0) return;
        if (caughtMaterial != null) {
            fishCaught.merge(caughtMaterial, amount, Integer::sum);
        }
        if (waterCatch) {
            waterFishCaught += amount;
        }
    }

    public int getCrafted(@Nullable Material material, @Nullable Collection<Material> materials, boolean distinct) {
        if (material != null) {
            return crafted.getOrDefault(material, 0);
        }
        if (materials != null && !materials.isEmpty()) {
            if (distinct) {
                int count = 0;
                for (Material mat : materials) {
                    if (crafted.getOrDefault(mat, 0) > 0) count++;
                }
                return count;
            }
            int sum = 0;
            for (Material mat : materials) {
                sum += crafted.getOrDefault(mat, 0);
            }
            return sum;
        }
        return crafted.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getConsumed(@Nullable Material material, boolean distinctFoods) {
        if (distinctFoods) {
            return (int) consumed.keySet().stream().filter(Material::isEdible).count();
        }
        if (material != null) {
            return consumed.getOrDefault(material, 0);
        }
        return consumed.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getItemBreaks(@Nullable Material material, @Nullable Collection<Material> materials) {
        if (material != null) {
            return broken.getOrDefault(material, 0);
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += broken.getOrDefault(mat, 0);
            }
            return sum;
        }
        return broken.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getTradeSpent(@Nullable Material material, @Nullable Collection<Material> materials) {
        if (material != null) {
            return tradeSpent.getOrDefault(material, 0);
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += tradeSpent.getOrDefault(mat, 0);
            }
            return sum;
        }
        return tradeSpent.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getFishCatches(@Nullable Material material, @Nullable Collection<Material> materials, boolean waterCatch) {
        if (material != null) {
            return fishCaught.getOrDefault(material, 0);
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += fishCaught.getOrDefault(mat, 0);
            }
            return sum;
        }
        return waterCatch ? waterFishCaught : fishCaught.values().stream().mapToInt(Integer::intValue).sum();
    }
}
